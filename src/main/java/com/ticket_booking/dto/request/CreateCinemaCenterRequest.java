package com.ticket_booking.dto.request;

public record CreateCinemaCenterRequest(
    String code,
    String name,
    String address
) {
    
}
