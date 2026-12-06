package com.ticket_booking.repository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ticket_booking.entity.Showtime;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, UUID>{
    boolean existsByRoomIdAndStartTime(UUID roomId, Instant startTime);
}
