package com.ticket_booking.entity;

// import java.math.BigDecimal;
// import java.time.Instant;
// import java.util.HashSet;
// import java.util.Set;
// import java.util.UUID;

// import com.ticket_booking.enums.BookingStatus;
// import com.ticket_booking.enums.PaymentStatus;

// import jakarta.persistence.*;
// import lombok.*;

// @Entity
// @Table(
//     name = "bookings",
//     uniqueConstraints = {
//         @UniqueConstraint(name = "uk_booking_code", columnNames = "booking_code"),
//         @UniqueConstraint(name = "uk_booking_idempotency", columnNames = "idempotency_key")
//     },
//     indexes = {
//         @Index(name = "idx_booking_user", columnList = "user_id"),
//         @Index(name = "idx_booking_showtime", columnList = "showtime_id"),
//         @Index(name = "idx_booking_status", columnList = "status"),
//         @Index(name = "idx_booking_created", columnList = "created_at")
//     }
// )
// @Getter
// @Setter
// @Builder
// @NoArgsConstructor
// @AllArgsConstructor
// @ToString(exclude = {"user", "showtime", "tickets"})
// @EqualsAndHashCode(onlyExplicitlyIncluded = true)
// public class Booking {

//     @Id
//     @GeneratedValue(strategy = GenerationType.UUID)
//     @EqualsAndHashCode.Include
//     private UUID id;

//     // ===== Định danh =====
//     @Column(name = "booking_code", nullable = false, unique = true, length = 50)
//     private String bookingCode;

//     // ===== Liên kết =====
//     @ManyToOne(fetch = FetchType.LAZY, optional = false)
//     @JoinColumn(name = "user_id", nullable = false)
//     private User user;

//     @ManyToOne(fetch = FetchType.LAZY, optional = false)
//     @JoinColumn(name = "showtime_id", nullable = false)
//     private Showtime showtime;

//     @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
//     @Builder.Default
//     private Set<Ticket> tickets = new HashSet<>();

//     // ===== Giá =====
//     @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
//     private BigDecimal subtotal;

//     @Column(name = "discount_amount", precision = 10, scale = 2)
//     @Builder.Default
//     private BigDecimal discountAmount = BigDecimal.ZERO;

//     @Column(name = "service_fee", precision = 10, scale = 2)
//     @Builder.Default
//     private BigDecimal serviceFee = BigDecimal.ZERO;

//     @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
//     private BigDecimal totalAmount;

//     // ===== Trạng thái =====
//     @Enumerated(EnumType.STRING)
//     @Column(name = "status", nullable = false, length = 20)
//     @Builder.Default
//     private BookingStatus status = BookingStatus.PENDING;

//     // ===== Hold token (fencing) =====
//     @Column(name = "hold_token", length = 100)
//     private String holdToken;

//     @Column(name = "hold_until")
//     private Instant holdUntil;

//     // ===== Idempotency =====
//     @Column(name = "idempotency_key", unique = true, length = 100)
//     private String idempotencyKey;

//     // ===== Payment =====
//     @Column(name = "payment_method", length = 30)
//     private String paymentMethod;

//     @Column(name = "payment_transaction_id", length = 100)
//     private String paymentTransactionId;

//     @Column(name = "paid_at")
//     private Instant paidAt;

//     @Enumerated(EnumType.STRING)
//     @Column(name = "payment_status", nullable = false, length = 20)
//     @Builder.Default
//     private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

//     // ===== Cancel/Refund =====
//     @Column(name = "cancelled_at")
//     private Instant cancelledAt;

//     @Column(name = "cancel_reason", length = 500)
//     private String cancelReason;

//     @Column(name = "cancelled_by")
//     private UUID cancelledBy;

//     @Column(name = "refunded_at")
//     private Instant refundedAt;

//     @Column(name = "refund_amount", precision = 10, scale = 2)
//     private BigDecimal refundAmount;

//     // ===== Contact =====
//     @Column(name = "contact_email", length = 255)
//     private String contactEmail;

//     @Column(name = "contact_phone", length = 20)
//     private String contactPhone;

//     @Column(name = "notes", length = 500)
//     private String notes;

//     // ===== Audit =====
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

//     // ===== Business methods =====

//     public boolean isPending() {
//         return status == BookingStatus.PENDING;
//     }

//     public boolean isConfirmed() {
//         return status == BookingStatus.CONFIRMED;
//     }

//     public boolean isCancellable() {
//         // Chỉ hủy được khi PENDING hoặc CONFIRMED + chưa xem phim
//         return (status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED)
//             && showtime.getStartTime().isAfter(Instant.now());
//     }

//     public void confirmPayment(String paymentMethod, String transactionId) {
//         this.status = BookingStatus.CONFIRMED;
//         this.paymentStatus = PaymentStatus.PAID;
//         this.paymentMethod = paymentMethod;
//         this.paymentTransactionId = transactionId;
//         this.paidAt = Instant.now();
//         this.holdToken = null;      // ← xóa hold token
//         this.holdUntil = null;
//     }

//     public void cancel(UUID cancelledBy, String reason) {
//         this.status = BookingStatus.CANCELLED;
//         this.cancelledAt = Instant.now();
//         this.cancelledBy = cancelledBy;
//         this.cancelReason = reason;
//     }

//     public void refund(BigDecimal amount) {
//         this.paymentStatus = PaymentStatus.REFUNDED;
//         this.refundedAt = Instant.now();
//         this.refundAmount = amount;
//         this.status = BookingStatus.REFUNDED;
//     }
// }
