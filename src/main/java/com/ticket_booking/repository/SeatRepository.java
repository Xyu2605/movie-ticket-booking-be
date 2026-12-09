package com.ticket_booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ticket_booking.entity.Seat;

@Repository 
public interface SeatRepository extends JpaRepository<Seat, Long>{
    boolean existsByName(String rowLabel, int columnPosition);
    
}
