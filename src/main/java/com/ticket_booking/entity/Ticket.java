package com.ticket_booking.entity;

// import java.math.BigDecimal;
// import java.time.Instant;
// import java.util.UUID;

// import com.ticket_booking.enums.TicketStatus;

// import jakarta.persistence.*;
// import lombok.*;

// @Entity
// @Table(
//     name = "tickets",
//     uniqueConstraints = {
//         @UniqueConstraint(name = "uk_ticket_code", columnNames = "ticket_code"),
//         @UniqueConstraint(name = "uk_ticket_showtime_seat", 
//                           columnNames = {"showtime_id", "seat_id"})
//     },
//     indexes = {
//         @Index(name = "idx_ticket_booking", columnList = "booking_id"),
//         @Index(name = "idx_ticket_status", columnList = "status")
//     }
// )
// @Getter
// @Setter
// @Builder
// @NoArgsConstructor
// @AllArgsConstructor
// @ToString(exclude = {"booking", "showtime", "seat"})
// @EqualsAndHashCode(onlyExplicitlyIncluded = true)
// public class Ticket {

//     @Id
//     @GeneratedValue(strategy = GenerationType.UUID)
//     @EqualsAndHashCode.Include
//     private UUID id;

//     @Column(name = "ticket_code", nullable = false, unique = true, length = 50)
//     private String ticketCode;

//     @ManyToOne(fetch = FetchType.LAZY, optional = false)
//     @JoinColumn(name = "booking_id", nullable = false)
//     private Booking booking;

//     @ManyToOne(fetch = FetchType.LAZY, optional = false)
//     @JoinColumn(name = "showtime_id", nullable = false)
//     private Showtime showtime;

//     @ManyToOne(fetch = FetchType.LAZY, optional = false)
//     @JoinColumn(name = "seat_id", nullable = false)
//     private Seat seat;

//     @Column(name = "price", nullable = false, precision = 10, scale = 2)
//     private BigDecimal price;

//     @Column(name = "discount", precision = 10, scale = 2)
//     private BigDecimal discount;

//     @Column(name = "final_price", nullable = false, precision = 10, scale = 2)
//     private BigDecimal finalPrice;

//     @Enumerated(EnumType.STRING)
//     @Column(name = "status", nullable = false, length = 20)
//     @Builder.Default
//     private TicketStatus status = TicketStatus.ACTIVE;

//     @Column(name = "checked_in_at")
//     private Instant checkedInAt;

//     @Column(name = "checked_in_by")
//     private UUID checkedInBy;

//     @Column(name = "created_at", nullable = false, updatable = false)
//     private Instant createdAt;

//     @Column(name = "updated_at", nullable = false)
//     private Instant updatedAt;

//     @PrePersist
//     protected void onCreate() {
//         this.createdAt = Instant.now();
//         this.updatedAt = Instant.now();
//     }

//     @PreUpdate
//     protected void onUpdate() {
//         this.updatedAt = Instant.now();
//     }

//     public boolean isActive() {
//         return status == TicketStatus.ACTIVE;
//     }

//     public boolean isUsed() {
//         return status == TicketStatus.USED;
//     }

//     public void markAsUsed(UUID staffId) {
//         this.status = TicketStatus.USED;
//         this.checkedInAt = Instant.now();
//         this.checkedInBy = staffId;
//     }
// }