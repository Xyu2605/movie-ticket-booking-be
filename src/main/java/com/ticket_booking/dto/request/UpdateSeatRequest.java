package com.ticket_booking.dto.request;

public record UpdateSeatRequest(
    String rowLabel,
    int columnPosition,
    Boolean isActive
) {
    
}
