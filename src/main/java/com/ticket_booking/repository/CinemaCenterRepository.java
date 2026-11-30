package com.ticket_booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ticket_booking.entity.CinemaCenter;

public interface CinemaCenterRepository extends JpaRepository<CinemaCenter, Long>{
    boolean existsByCode(String code);
    boolean existsByName(String name);
}
