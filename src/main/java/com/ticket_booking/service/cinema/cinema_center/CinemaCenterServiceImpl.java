package com.ticket_booking.service.cinema.cinema_center;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.ticket_booking.dto.CinemaCenterDto;
import com.ticket_booking.dto.request.CreateCinemaCenterRequest;
import com.ticket_booking.entity.CinemaCenter;
import com.ticket_booking.enums.ErrorCode;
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
    
    @Override
    public CinemaCenter getCinemaCennterEntityById(Long id){
        CinemaCenter cinemaCenter = cinemaCenterRepository.findById(id)
            .orElseThrow(()-> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));

        return cinemaCenter;
    }

    @Override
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
}
