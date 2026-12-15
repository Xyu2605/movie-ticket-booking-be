package com.ticket_booking.entity;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.DialectOverride.JoinFormula;

import jakarta.annotation.Generated;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "cinema_room",
    schema = "cinema",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_room_center_name", columnNames = "name")
    }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CinemaRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "code")
    private String code;

    @Column (name = "is_active")
    private boolean isActive;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "cinema_center_id",
        nullable = false
    )
    private CinemaCenter cinemaCenter;

    @OneToMany(mappedBy = "cinemaRoom", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Seat> seats = new HashSet<>();

    @OneToMany(mappedBy = "cinemaRoom", fetch = FetchType.LAZY)
    private Set<Showtime> showtimes = new HashSet<>();

    @Column(name = "created_At")
    Instant createdAt;

    @Column(name = "updated_At")
    Instant updatedAt;

    @PrePersist
    private void onCreate(){
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
        this.isActive = true;
    }

    @PreUpdate
    private void onUpdate(){
        Instant now = Instant.now();
        this.updatedAt = now;
    }
}
