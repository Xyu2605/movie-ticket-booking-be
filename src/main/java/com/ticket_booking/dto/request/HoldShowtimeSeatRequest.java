package com.ticket_booking.dto.request;

import java.util.UUID;

public record HoldShowtimeSeatRequest(
    UUID userId,
    UUID showtimeId,
    Long expectedVersion
) {
    
}
