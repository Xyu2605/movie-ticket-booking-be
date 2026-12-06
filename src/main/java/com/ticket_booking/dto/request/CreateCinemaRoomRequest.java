package com.ticket_booking.dto.request;

public record CreateCinemaRoomRequest(
    Long centerId,
    String name,
    String code
) {
    
}
