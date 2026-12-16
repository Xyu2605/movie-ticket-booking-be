package com.ticket_booking.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ticket_booking.entity.StaffCenterAssignment;
import com.ticket_booking.entity.StaffCenterAssignmentId;

@Repository
public interface StaffCenterAssignmentRepository
        extends JpaRepository<StaffCenterAssignment, StaffCenterAssignmentId> {

    boolean existsByUser_IdAndCinemaCenter_Id(
        UUID userId,
        Long centerId
    );

    @Query("""
        SELECT sca.cinemaCenter.id
        FROM StaffCenterAssignment sca
        WHERE sca.user.id = :userId
    """)
    List<Long> findCenterIdsByUserId(@Param("userId") UUID userId);
}