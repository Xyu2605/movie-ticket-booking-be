package com.ticket_booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ticket_booking.entity.CinemaCenter;

@Repository
public interface CinemaCenterRepository extends JpaRepository<CinemaCenter, Long>{
    boolean existsByCode(String code);
    boolean existsByName(String name);
}
