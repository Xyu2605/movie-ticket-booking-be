package com.ticket_booking.dto.response;

import java.util.List;
import java.util.UUID;

import com.ticket_booking.enums.RoleCode;

public record CachedUserPrincipal(
    UUID id,
    String email,
    RoleCode role,
    boolean active,
    List<String> permissions
) {
    
}
