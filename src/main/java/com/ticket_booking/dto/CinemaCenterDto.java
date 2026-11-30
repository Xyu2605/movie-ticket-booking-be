package com.ticket_booking.dto;

import java.time.Instant;
import java.util.Set;

public record CinemaCenterDto(
    Long id,
    String code,
    String name,
    Set<CinemaRoomDto> cinemaRoomDtos,
    Instant createdAt,
    Instant updatedAt
) {}