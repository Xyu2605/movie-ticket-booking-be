package com.ticket_booking.service.permission;

import org.springframework.security.core.Authentication;

public interface PermissionService {
    boolean hasPermission(Authentication authentication, String permissionCode);
    boolean canAccessCenter(Authentication authentication, Long centerId);
}
