package com.ticket_booking.service.permission;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.ticket_booking.enums.RoleCode;
import com.ticket_booking.repository.StaffCenterAssignmentRepository;

import lombok.RequiredArgsConstructor;

@Service("permissionService")
@RequiredArgsConstructor  
public class PermissionServiceImpl implements PermissionService{
    private final StaffCenterAssignmentRepository assignmentRepository;

    @Override
    public boolean hasPermission(Authentication authentication, String permissionCode) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(permissionCode));
    }

    @Override
    public boolean canAccessCenter(Authentication authentication, Long centerId) {
        // if (!(authentication.getPrincipal() instanceof AuthenticatedUser user)) return false;

        // if (user.role() == RoleCode.ADMIN) return true;
        // if (user.role() == RoleCode.STAFF) {
        //     return assignmentRepository.existsByUserIdAndCenterId(user.id(), centerId);
        // }
        return false;   // customer không quản lý rạp
    }
}
