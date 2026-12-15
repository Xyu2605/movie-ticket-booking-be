package com.ticket_booking.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ticket_booking.entity.StaffCenterAssignment;
import com.ticket_booking.entity.StaffCenterAssignmentId;

@Repository 
public interface StaffCenterAssignmentRepository extends JpaRepository<StaffCenterAssignment, StaffCenterAssignmentId> {
    boolean existsByUserIdAndCenterId(UUID userId, Long centerId);
    List<Long> findCenterIdsByUserId(UUID userId);
}
