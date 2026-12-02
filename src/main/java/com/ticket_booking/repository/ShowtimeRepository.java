package com.ticket_booking.repository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ticket_booking.entity.Showtime;

public interface ShowtimeRepository extends JpaRepository<Showtime, UUID>{
    boolean existsByRoomIdAndStartTime(UUID roomId, Instant startTime);
}
