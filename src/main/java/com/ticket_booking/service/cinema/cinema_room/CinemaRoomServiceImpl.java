package com.ticket_booking.service.cinema.cinema_room;

import java.time.Duration;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ticket_booking.repository.CinemaRoomRepository;
import com.ticket_booking.service.cinema.cinema_center.CinemaCenterService;
import com.ticket_booking.service.redis.RedisService;
import com.ticket_booking.dto.CinemaRoomDto;
import com.ticket_booking.dto.request.CreateCinemaRoomRequest;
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
        String key = RedisKey.cinemaRoomById(savedRoom.getId(), cinemaCenter.getId());
        redisService.evictAfterCommit(List.of(key));
        return dto;
    }
    
    private void setCachedCinemaRoomDto(String key, CinemaRoomDto value){
        try{
            redisService.set(key, value, Duration.ofMinutes(15));
            log.info("[CACHE SET], key:{}",key );
        } catch(Exception e){
            log.warn("Redis unavailable. [Set false]");
        }        
    }
}
