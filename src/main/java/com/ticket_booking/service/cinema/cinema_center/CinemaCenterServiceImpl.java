package com.ticket_booking.service.cinema.cinema_center;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ticket_booking.dto.CinemaCenterDto;
import com.ticket_booking.dto.request.CreateCinemaCenterRequest;
import com.ticket_booking.dto.request.UpdateCinemaCenterRequest;
import com.ticket_booking.entity.CinemaCenter;
import com.ticket_booking.enums.ErrorCode;
import com.ticket_booking.enums.RedisKey;
import com.ticket_booking.exception.ApiException;
import com.ticket_booking.mapper.CinemaCenterMapper;
import com.ticket_booking.repository.CinemaCenterRepository;
import com.ticket_booking.service.redis.RedisService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class CinemaCenterServiceImpl implements CinemaCenterService{
    private final CinemaCenterRepository cinemaCenterRepository;
    private final RedisService<String,String,CinemaCenterDto> redisService;
    private final CinemaCenterMapper cinemaCenterMapper;
    // private final StringRedisTemplate stringRedisTemplate;
    // private final ObjectMapper objectMapper;
    
    @Override
    public CinemaCenter getCinemaCenterEntityById(Long id){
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

        CinemaCenter cinemaCenter = getCinemaCenterEntityById(centerId);
        CinemaCenterDto cinemaCenterDto = cinemaCenterMapper.toDto(cinemaCenter);
        setCachedCinemaCenterDto(key, cinemaCenterDto);
        setCachedCinemaCenterDto(RedisKey.CINEMA_CENTER_BY_NAME + cinemaCenter.getName(), cinemaCenterDto);
        return cinemaCenterDto;
    }
    
    @Override
    public List<CinemaCenterDto> getAll(){
        // Optional<List<CinemaCenterDto>> cached = getCachedAllCinemaCenters(RedisKey.ALL_CINEMA_CENTERS_KEY);
        // if(cached.isPresent()){
        //     return cached.get();
        // }
        List<CinemaCenterDto>  cinemaCenters = cinemaCenterRepository.findAll()
            .stream()
            .map(cinemaCenterMapper :: toDto)
            .collect(Collectors.toList());
        // setCachedAllCinemaCenter(RedisKey.ALL_CINEMA_CENTERS_KEY, cinemaCenters);    
        return cinemaCenters;
    }

    // private Optional<List<CinemaCenterDto>> getCachedAllCinemaCenters(String key) {
    //     try {
    //         String json = stringRedisTemplate.opsForValue().get(key);

    //         if (json == null) {
    //             log.debug("[Cache MISS] {}", key);
    //             return Optional.empty();
    //         }

    //         JavaType listType = objectMapper.getTypeFactory()
    //                 .constructCollectionType(
    //                         List.class,
    //                         CinemaCenterDto.class
    //                 );

    //         List<CinemaCenterDto> cached =
    //                 objectMapper.readValue(json, listType);

    //         log.info("[Cache HIT] {}", key);
    //         return Optional.of(cached);

    //     } catch (Exception e) {
    //         log.warn("[Cache Error] Redis read failed. key={}", key, e);
    //         return Optional.empty();
    //     }
    // }

    // private void setCachedAllCinemaCenter(String key, List<CinemaCenterDto> cinemaCenters) {
    //     try {
    //         String json = objectMapper.writeValueAsString(cinemaCenters);

    //         stringRedisTemplate.opsForValue().set(
    //                 key,
    //                 json,
    //                 Duration.ofMinutes(15)
    //         );

    //         log.info("[CACHE SET] key={}", key);

    //     } catch (Exception e) {
    //         log.warn("[Cache Error] Redis write failed. key={}", key, e);
    //     }
    // }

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
            newCinemaCenter.setAddress(request.address());
            CinemaCenter saved = cinemaCenterRepository.save(newCinemaCenter);
            redisService.evictAfterCommit(List.of(RedisKey.ALL_CINEMA_CENTERS_KEY));
            CinemaCenterDto dto = cinemaCenterMapper.toDto(saved);
            return dto;
        }
    }

    @Override
    @Transactional
    public void delete(Long centerId){
        CinemaCenter cinemaCenter = getCinemaCenterEntityById(centerId);
        cinemaCenterRepository.delete(cinemaCenter);
        redisService.evictAfterCommit(List.of(RedisKey.CINEMA_CENTER_BY_ID + centerId, RedisKey.ALL_CINEMA_CENTERS_KEY));
    }

    @Override
    @Transactional
    public void updateCinemaCenter(Long centerId, UpdateCinemaCenterRequest request){
        CinemaCenter center = getCinemaCenterEntityById(centerId);
        if(request != null){
            String oldName = center.getName();
            if(request.code() != null){
                center.setCode(request.code());
            }
            if(request.name() != null){
                center.setName(request.name());
            }
            if(request.address() != null){
                center.setAddress(request.address());
            }
            cinemaCenterRepository.save(center);
            redisService.evictAfterCommit(List.of(
                RedisKey.CINEMA_CENTER_BY_ID + centerId,
                RedisKey.CINEMA_CENTER_BY_NAME + oldName,
                RedisKey.CINEMA_CENTER_BY_NAME + center.getName(),
                RedisKey.ALL_CINEMA_CENTERS_KEY
            ));
        }
    }
}
