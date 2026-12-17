package com.ticket_booking.service.permission;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.ticket_booking.enums.RoleCode;
import com.ticket_booking.repository.StaffCenterAssignmentRepository;
import com.ticket_booking.security.user.CustomUserDetails;

import lombok.RequiredArgsConstructor;

@Service("permissionService")
@RequiredArgsConstructor  
public class PermissionServiceImpl implements PermissionService{
    private final StaffCenterAssignmentRepository staffCenterAssignmentRepository;

    @Override
    public boolean hasPermission(Authentication authentication, String permissionCode) {
        if(authentication == null || !authentication.isAuthenticated()){
            return false;
        }

        return authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(permissionCode));
    }

    @Override
    public boolean canAccessCenter(Authentication authentication, Long centerId) {
        if (authentication == null || !authentication.isAuthenticated() || centerId == null) {
            return false;
        }

        Object principal = authentication.getPrincipal();
        if(!(principal instanceof CustomUserDetails user)){
            return false;
        }

        boolean isAdmin = user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) {
            return  true;
        }

        boolean isStaff = user.getAuthorities().stream().anyMatch(s -> s.getAuthority().equals("ROLE_STAFF"));
        if(isStaff){
            return staffCenterAssignmentRepository.existsByUser_IdAndCinemaCenter_Id(user.getId(), centerId);
        }

        return  false;
    }
}
