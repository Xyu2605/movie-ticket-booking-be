package com.ticket_booking.service.cinema.cinema_center;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.ticket_booking.dto.CinemaCenterDto;
import com.ticket_booking.dto.request.CreateCinemaCenterRequest;
import com.ticket_booking.entity.CinemaCenter;
import com.ticket_booking.enums.ErrorCode;
import com.ticket_booking.enums.RedisKey;
import com.ticket_booking.exception.ApiException;
import com.ticket_booking.mapper.CinemaCenterMapper;
import com.ticket_booking.repository.CinemaCenterRepository;
import com.ticket_booking.service.redis.RedisService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CinemaCenterServiceImpl implements CinemaCenterService{
    private final CinemaCenterRepository cinemaCenterRepository;
    private final RedisService<String,String,CinemaCenterDto> redisService;
    private final CinemaCenterMapper cinemaCenterMapper;
    private final StringRedisTemplate stringRedisTemplate;
    
    @Override
    public CinemaCenter getCinemaCennterEntityById(Long id){
        CinemaCenter cinemaCenter = cinemaCenterRepository.findById(id)
            .orElseThrow(()-> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        // CinemaCenterDto dto = cinemaCenterMapper.toDto(cinemaCenter);
        // setCachedCinemaCenterDto(RedisKey.CINEMA_CENTER_BY_ID + cinemaCenter.getId(), dto);
        return cinemaCenter;
    }

    @Override
    public CinemaCenterDto getCinemaCenterDtoById(Long centerId){
        String key = RedisKey.CINEMA_CENTER_BY_ID + centerId;
        Optional<CinemaCenterDto> cachedCenter = getCachedCinemaCenterDto(key);
        if(cachedCenter.isPresent()){
            log.info("Cinema center dto: {}", cachedCenter.get());
            return cachedCenter.get();
        }

        CinemaCenter cinemaCenter = getCinemaCennterEntityById(centerId);
        CinemaCenterDto cinemaCenterDto = cinemaCenterMapper.toDto(cinemaCenter);
        setCachedCinemaCenterDto(key, cinemaCenterDto);
        return cinemaCenterDto;
    }

    @Override
    public List<CinemaCenterDto> getAll(){
        return cinemaCenterRepository.findAll()
            .stream()
            .map(cinemaCenterMapper :: toDto)
            .collect(Collectors.toList());
    }

    private Optional<CinemaCenterDto> getCachedCinemaCenterDto(String key){
        try{
            CinemaCenterDto cinemaCenterDto; 
            cinemaCenterDto = redisService.get(key);
            if( cinemaCenterDto == null){
                log.debug("[Cache MISS] {}", key);
                return Optional.empty();
            }
            log.info("[Cache HIT] {}", key);
            return Optional.of(cinemaCenterDto);
        } catch(Exception e){
            log.warn("[Cache Error] Redis read failed. key={}, error={}", key, e.getMessage());
            return Optional.empty();
        }
    }

    private void setCachedCinemaCenterDto(String key, CinemaCenterDto dto){
        try{
            redisService.set(key, dto, Duration.ofMinutes(15));
            log.info("[CACHE SET], key:{}",key );
        } catch(Exception e){
            log.warn("Redis unavailable. [Set false]");
        }
    }
        


    @Override
    @Transactional
    public CinemaCenterDto createCinemaCenter(CreateCinemaCenterRequest request){
        boolean isExisted = cinemaCenterRepository.existsByCode(request.code()) || cinemaCenterRepository.existsByName(request.name());
        if(isExisted){
            throw new ApiException(ErrorCode.CINEMA_CENTER_ALREADY_EXISTED);
        } else {
            CinemaCenter newCinemaCenter = new CinemaCenter();
            newCinemaCenter.setName(request.name());
            newCinemaCenter.setCode(request.code());
            CinemaCenter saved = cinemaCenterRepository.save(newCinemaCenter);
            CinemaCenterDto dto = cinemaCenterMapper.toDto(saved);
            return dto;
        }
    }

    @Override
    @Transactional
    public void delete(Long centerId){
        String key = RedisKey.CINEMA_CENTER_BY_ID + centerId;
        CinemaCenter cinemaCenter = getCinemaCennterEntityById(centerId);
        cinemaCenterRepository.delete(cinemaCenter);
        evictAfterCommit(key);

    }

    private void evictAfterCommit(String key) {
        // kiem tran transction con hoatt dong khong?
        if (!TransactionSynchronizationManager.isSynchronizationActive() || !TransactionSynchronizationManager.isActualTransactionActive()) {
            log.warn("No active transaction. Evicting cache immediately.");
            tryEvict(key);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                tryEvict(key);
            }
        });
    }

    private void tryEvict(String key) {
        try {
            redisService.delete(key);
            log.info("[CACHE EVICT] key={}", key);
        } catch (Exception e) {
            log.warn(
                "[Cache Error] Redis delete failed. key={}",
                key,
                e
            );
        }
    }
}
