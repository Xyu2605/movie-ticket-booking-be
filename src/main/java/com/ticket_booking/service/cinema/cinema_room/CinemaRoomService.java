package com.ticket_booking.service.cinema.cinema_room;

import com.ticket_booking.entity.CinemaRoom;
import com.ticket_booking.dto.CinemaRoomDto;
import com.ticket_booking.dto.request.CreateCinemaRoomRequest;

public interface CinemaRoomService {
    CinemaRoom getCinemaRoomEntityById(Long centerId, Long id);
    CinemaRoomDto getCinemaRoomDtoById(Long centerId, Long id);
    CinemaRoomDto createCinemaRoom(CreateCinemaRoomRequest request);

}
