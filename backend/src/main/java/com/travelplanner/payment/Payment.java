package com.travelplanner.payment;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "payments") @Getter @Setter @NoArgsConstructor
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 64) private String paymentId;
    @Column(nullable = false, unique = true, length = 100) private String orderId;
    @Column(length = 100) private String razorpayPaymentId;
    @Column(length = 255) private String razorpaySignature;
    @Column(nullable = false) private Long tripId;
    @Column(nullable = false) private Long userId;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 10) private String currency;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private PaymentStatus status;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
    @Column(nullable = false) private LocalDateTime updatedAt;
    @Column(length = 50) private String paymentMethod;
    @Column(unique = true, length = 100) private String receiptNumber;
    @Column(length = 500) private String receiptFilePath;
    @PrePersist void created() { LocalDateTime now = LocalDateTime.now(); createdAt = now; updatedAt = now; }
    @PreUpdate void updated() { updatedAt = LocalDateTime.now(); }
}
