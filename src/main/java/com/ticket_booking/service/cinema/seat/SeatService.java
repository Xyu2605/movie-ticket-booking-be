package com.ticket_booking.service.cinema.seat;

import java.util.UUID;

import com.ticket_booking.dto.SeatDto;
import com.ticket_booking.entity.Seat;

public interface SeatService {
    Seat getSeatEntityById(Long id);
    SeatDto getSeatDtoById(Long id);
    SeatDto createSeat();
}
