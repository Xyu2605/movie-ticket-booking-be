package com.ticket_booking.dto;

import java.time.Instant;

public record CinemaRoomDto(
    Long id,
    String code,
    String name,
    Long cinemaCenterId,
    Instant createdAt,
    Instant updatedAt
) {
    
}
