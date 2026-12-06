package com.ticket_booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ticket_booking.entity.CinemaRoom;

@Repository
public interface CinemaRoomRepository  extends JpaRepository<CinemaRoom, Long>{
    boolean existsByCodeAndCinemaCenterId(String code,Long centerId);

    @Query("""
        SELECT CASE WHEN COUNT(cr) > 0 THEN true ELSE false END
        FROM CinemaRoom cr
        WHERE LOWER(cr.name) = LOWER(:name)
        AND cr.cinemaCenter.id = :centerId
    """)
    boolean existsByNameIgnoreCaseAndCinemaCenterId(
        @Param("name") String name,
        @Param("centerId") Long centerId
    );

    CinemaRoom findByName(String name);
}
