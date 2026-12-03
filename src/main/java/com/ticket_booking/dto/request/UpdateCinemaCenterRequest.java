package com.ticket_booking.dto.request;

public record UpdateCinemaCenterRequest(
    String code,
    String name, 
    String address,
    boolean isActive
) {
    
}
