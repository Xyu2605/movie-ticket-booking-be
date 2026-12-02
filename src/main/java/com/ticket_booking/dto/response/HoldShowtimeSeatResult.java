package com.ticket_booking.dto.response;

import java.time.Instant;
import java.util.UUID;

public record HoldShowtimeSeatResult(
    UUID holdToken,
    Instant expiresAt 
) {
    
}
