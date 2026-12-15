package com.ticket_booking.dto;

import java.util.Set;

public record PermissionDto(
    Long id,
    String code,
    String description,
    String resource,
    String action
) {
    
}
