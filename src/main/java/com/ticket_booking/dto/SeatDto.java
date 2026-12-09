package com.ticket_booking.dto;

import java.time.Instant;

import com.ticket_booking.enums.SeatType;

public record SeatDto(
    Long id,
    Long cinemaRoomId,
    String rowLabel,
    int columnPosition,
    SeatType seatType,
    boolean isActive,
    Instant createdAt,
    Instant updatedAt
) {
    
}
