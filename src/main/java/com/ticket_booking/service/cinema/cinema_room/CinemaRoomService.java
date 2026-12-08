package com.ticket_booking.service.cinema.cinema_room;

import com.ticket_booking.entity.CinemaRoom;

import java.util.List;

import com.ticket_booking.dto.CinemaRoomDto;
import com.ticket_booking.dto.request.CreateCinemaRoomRequest;
import com.ticket_booking.dto.request.UpdateCinemaRoomRequest;

public interface CinemaRoomService {
    CinemaRoom getCinemaRoomEntityById(Long centerId, Long id);
    CinemaRoomDto getCinemaRoomDtoById(Long centerId, Long id);
    CinemaRoomDto createCinemaRoom(CreateCinemaRoomRequest request);
    List<CinemaRoomDto> getAll(Long centerId);
    void updateCinemaRoom(Long centerId, Long id, UpdateCinemaRoomRequest request);
    void deleteCinemaRoom(Long centerId, Long id);
}
