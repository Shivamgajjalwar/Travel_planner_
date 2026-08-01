package com.travelplanner.entity;

import com.travelplanner.constants.BookingStatus;
import com.travelplanner.constants.BookingType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingType bookingType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    @Column(length = 255)
    private String provider;

    @Column(length = 255)
    private String providerBookingId;

    @Column(nullable = false)
    private LocalDate bookingDate;

    @Column(nullable = false)
    private LocalDate travelDate;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false, length = 10)
    private String currency;

    @Column(length = 2000)
    private String notes;

    // Selected flight snapshot, retained for both booking journeys.
    @Column(length = 120) private String airline;
    @Column(length = 80) private String flightNumber;
    @Column(length = 80) private String origin;
    @Column(length = 80) private String destination;
    @Column(length = 80) private String departure;
    @Column(length = 80) private String arrival;
    @Column(length = 40) private String duration;
    private Double estimatedFare;

    private Integer passengerCount;
    @Column(length = 30) private String paymentStatus;
    private LocalDateTime paymentDate;
    @Column(length = 60) private String paymentMethod;
    @Column(length = 100) private String transactionReference;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (bookingDate == null) {
            bookingDate = LocalDate.now();
        }
        if (status == null) {
            status = BookingStatus.PENDING;
        }
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
