package com.ticket_booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ticket_booking.entity.CinemaRoom;

public interface CinemaRoomRepository  extends JpaRepository<CinemaRoom, Long>{
    boolean existsByCode(String code);

    CinemaRoom findByName(String name);
}
