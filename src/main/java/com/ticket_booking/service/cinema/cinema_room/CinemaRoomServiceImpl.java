package com.ticket_booking.service.cinema.cinema_room;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ticket_booking.repository.CinemaRoomRepository;
import com.ticket_booking.service.cinema.cinema_center.CinemaCenterService;
import com.ticket_booking.service.redis.RedisService;
import com.ticket_booking.dto.CinemaRoomDto;
import com.ticket_booking.dto.request.CreateCinemaRoomRequest;
import com.ticket_booking.dto.request.UpdateCinemaRoomRequest;
import com.ticket_booking.entity.CinemaCenter;
import com.ticket_booking.entity.CinemaRoom;
import com.ticket_booking.enums.ErrorCode;
import com.ticket_booking.enums.RedisKey;
import com.ticket_booking.exception.ApiException;
import com.ticket_booking.mapper.CinemaRoomMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CinemaRoomServiceImpl implements CinemaRoomService{
    private final CinemaRoomRepository cinemaRoomRepository;
    private final CinemaCenterService cinemaCenterService;
    private final CinemaRoomMapper cinemaRoomMapper;
    private final RedisService<String,String,CinemaRoomDto> redisService;
    private final RedisService<String, String, List<CinemaRoomDto>> roomListRedisService;

    @Override
    @Transactional
    public CinemaRoomDto createCinemaRoom(CreateCinemaRoomRequest request){
        if(request == null || request.code() == null || request.name() == null){
            throw new ApiException(ErrorCode.MISSING_REQUEST_PARAMETER);
        }
        String name = request.name().trim();
        String code = request.code().trim();
        boolean isExisted = cinemaRoomRepository.existsByCodeAndCinemaCenterId(code, request.centerId()) 
            || cinemaRoomRepository.existsByNameIgnoreCaseAndCinemaCenterId(name, request.centerId());
        if(isExisted){
            throw new ApiException(ErrorCode.CINEMA_ROOM_ALREADY_EXISTED);
        }

        CinemaCenter cinemaCenter = cinemaCenterService.getCinemaCenterEntityById(request.centerId());
        CinemaRoom newCinemaRoom = new CinemaRoom();
        newCinemaRoom.setName(name);
        newCinemaRoom.setCode(code);
        newCinemaRoom.setCinemaCenter(cinemaCenter);
        CinemaRoom savedRoom = cinemaRoomRepository.save(newCinemaRoom);
        log.info("Create new cinema room id:{}, center:{}", savedRoom.getId(), cinemaCenter.getId());
        CinemaRoomDto dto = cinemaRoomMapper.toDto(savedRoom);
        String key = RedisKey.cinemaRoomById(cinemaCenter.getId(), savedRoom.getId());
        redisService.evictAfterCommit(List.of(key));
        return dto;
    }

    @Override 
    public CinemaRoom getCinemaRoomEntityById(Long centerId, Long id){
        CinemaRoom cinemaRoom = cinemaRoomRepository.findByCenterIdAndId(centerId, id)
            .orElseThrow(()-> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        log.info("Cinema room found, id={}, centerId={}",
            cinemaRoom.getId(),
            cinemaRoom.getCinemaCenter().getId()
        );
        return cinemaRoom;
    }

    @Override 
    public CinemaRoomDto getCinemaRoomDtoById(Long centerId, Long id){
        if(centerId == null || id == null){
            throw new ApiException(ErrorCode.MISSING_REQUEST_PARAMETER);
        }
        String key = RedisKey.cinemaRoomById(centerId, id);
        Optional<CinemaRoomDto> cached = getCachedCinemaRoomDto(key);
        if(cached.isPresent()){
            return cached.get();
        }

        CinemaRoom cinemaRoom = getCinemaRoomEntityById(centerId, id);
        CinemaRoomDto dto = cinemaRoomMapper.toDto(cinemaRoom);
        setCachedCinemaRoomDto(key, dto);
        return dto;
    } 

    @Override 
    @Transactional (readOnly = true)
    public List<CinemaRoomDto> getAll(Long centerId){
        List<CinemaRoom> cinemaRooms = cinemaRoomRepository.findAllByCinemaCenterId(centerId);
        List<CinemaRoomDto> cinemaRoomDtos = new ArrayList<>();
        for(CinemaRoom cr : cinemaRooms){
            CinemaRoomDto dto = cinemaRoomMapper.toDto(cr);
            cinemaRoomDtos.add(dto);
        }
        log.debug("all cinema room :{}", cinemaRoomDtos);
        return cinemaRoomDtos;
    }

    @Override
    @Transactional
    public void updateCinemaRoom(Long centerId,Long id,UpdateCinemaRoomRequest request) {
        if (centerId == null || id == null || request == null) {
            throw new ApiException(ErrorCode.MISSING_REQUEST_PARAMETER);
        }

        CinemaRoom cinemaRoom = getCinemaRoomEntityById(centerId, id);
        if (request.code() != null) {
            String code = request.code().trim();

            if (code.isBlank()) {
                throw new ApiException(ErrorCode.MISSING_REQUEST_PARAMETER);
            }

            boolean codeExisted = cinemaRoomRepository.existsByCodeAndCinemaCenterId(code, centerId);

            if (codeExisted) {
                throw new ApiException(ErrorCode.CINEMA_ROOM_ALREADY_EXISTED);
            }

            cinemaRoom.setCode(code);
        }
        if (request.name() != null) {
            String oldName = cinemaRoom.getName();
            String name = request.name().trim();
            if (name.isBlank()) {
                throw new ApiException(ErrorCode.MISSING_REQUEST_PARAMETER);
            }
            boolean nameExisted = cinemaRoomRepository.existsByNameIgnoreCaseAndCinemaCenterId(name, centerId);
            if (nameExisted) {
                throw new ApiException(ErrorCode.CINEMA_ROOM_ALREADY_EXISTED);
            }
            cinemaRoom.setName(name);
        }
        if (request.isActive() != null) {
            cinemaRoom.setActive(request.isActive());
        }
        redisService.evictAfterCommit(List.of(RedisKey.cinemaRoomById(centerId, id)));
        cinemaRoomRepository.save(cinemaRoom);
    }

    @Override 
    @Transactional 
    public  void deleteCinemaRoom(Long centerId, Long id){
        if (centerId == null || id == null) {
            throw new ApiException(ErrorCode.MISSING_REQUEST_PARAMETER);
        }
        CinemaRoom cinemaRoom = getCinemaRoomEntityById(centerId, id);
        cinemaRoomRepository.delete(cinemaRoom);
        redisService.evictAfterCommit(List.of(RedisKey.cinemaRoomById(centerId, id)));
    }
    
    private void setCachedCinemaRoomDto(String key, CinemaRoomDto value){
        try{
            redisService.set(key, value, Duration.ofMinutes(15));
            log.info("[CACHE SET], key:{}",key );
        } catch(Exception e){
            log.warn("Redis unavailable. [Set false]");
        }        
    }

    private Optional<CinemaRoomDto> getCachedCinemaRoomDto(String key){
        CinemaRoomDto cinemaRoomDto;
        try{
            cinemaRoomDto = redisService.get(key);
        } catch (Exception e){
            log.warn("[Cache Error] Redis read failed. key={}, error={}", key, e.getMessage());
            return Optional.empty();
        }

        if(cinemaRoomDto == null){
            log.debug("[Cache MISS] {}", key);
            return Optional.empty();
        }
        log.info("[Cache HIT] key{}, value{}", key, cinemaRoomDto);
        return Optional.of(cinemaRoomDto);
    }
}
