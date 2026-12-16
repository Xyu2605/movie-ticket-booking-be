package com.ticket_booking.repository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ticket_booking.entity.ShowtimeSeat;
import com.ticket_booking.enums.SeatStatus;

@Repository
public interface ShowtimeSeatRepository extends JpaRepository<ShowtimeSeat, UUID>{
    
    // @Modifying(//Vì bulk UPDATE không tự đồng bộ trạng thái entity đang được quản lý
    //     flushAutomatically = true, //Flush các thay đổi đang chờ trước khi chạy query.
    //     clearAutomatically = true //Clear persistence context sau khi chạy query để tránh dùng entity cũ trong bộ nhớ.
    // )
    // @Query("""
    //     UPDATE ShowtimeSeat s
    //     SET s.seatStatus = :holding      
    //         s.heldByUserId = :userId
    //         s.holdExpiresAt = :expiresAt,
    //         s.version = s.version +1,
    //         s.updatedAt = :now
    //     WHERE s.id = :seatId,
    //         AND s.showtime.id = :showtimeId
    //         AND s.version = :expectedVersion
    //         AND (
    //             s.seatStatus = :available
    //             OR (
    //                 s.seatStatus = :holding
    //                 AND s.holdExpiresAt <= :now
    //             )
    //         )

    // """)
    // // Giu ghe thang cong ver +=1
    // int tryHoldSeat(
    //     @Param("seatId") UUID seatId,
    //     @Param("showtimeId") UUID showtimeId,
    //     @Param("userId") UUID userId,
    //     @Param("holdToken") UUID holdToken,
    //     @Param("expectedVersion") Long expectedVersion,
    //     @Param("available") SeatStatus available,
    //     @Param("holding") SeatStatus holding,
    //     @Param("expiresAt") Instant expiresAt,
    //     @Param("now") Instant now
    // );
}
