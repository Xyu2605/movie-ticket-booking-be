package com.ticket_booking.service.cinema.seat;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ticket_booking.dto.SeatDto;
import com.ticket_booking.dto.request.CreateSeatLayoutRequest;
import com.ticket_booking.entity.CinemaRoom;
import com.ticket_booking.enums.ErrorCode;
import com.ticket_booking.exception.ApiException;
import com.ticket_booking.repository.SeatRepository;
import com.ticket_booking.service.cinema.cinema_room.CinemaRoomService;
import com.ticket_booking.service.redis.RedisService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service 
@RequiredArgsConstructor 
@Slf4j 
public class SeatServiceImpl implements SeatService{
    // private final SeatRepository seatRepository;
    // private final RedisService<String, String, SeatDto> redisService;
    // private final CinemaRoomService cinemaRoomService;

    // @Override
    // @Transactional  
    // public List<SeatDto> createSeats(Long roomId, CreateSeatLayoutRequest request){
    //     if(roomId == null || request == null || request.seats().isEmpty()){
    //         throw new ApiException(ErrorCode.MISSING_REQUEST_PARAMETER);
    //     }
    //     CinemaRoom cinemaRoom = cinemaRoomService.getCinemaRoomEntityById(roomId, roomId);
        
    // }
}
