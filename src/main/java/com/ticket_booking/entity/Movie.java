package com.ticket_booking.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter 
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Movie {
    private UUID id;
    private String name;
    private String decscription;
    private float rating;
    private MovieCategory movieCategory;
    private boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
}
