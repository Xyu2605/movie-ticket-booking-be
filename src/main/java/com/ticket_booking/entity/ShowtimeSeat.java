package com.ticket_booking.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "showtime_seat",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_showtime_seat",
        columnNames = {"showtime_id", "seat_id"}
    )
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ShowtimeSeat {
    private UUID id;

    private Seat seat;
    
}
