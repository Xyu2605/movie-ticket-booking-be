package com.ticket_booking.dto.request;

public record UpdateCinemaRoomRequest(
    String code,
    String name,
    Boolean isActive
) {
    
}
