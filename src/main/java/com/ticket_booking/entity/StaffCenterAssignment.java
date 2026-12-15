
package com.ticket_booking.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(
    name = "staff_center_assignments",
    schema = "cinema"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StaffCenterAssignment {

    @EmbeddedId
    private StaffCenterAssignmentId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("centerId")
    @JoinColumn(name = "center_id", nullable = false)
    private CinemaCenter cinemaCenter;
}
