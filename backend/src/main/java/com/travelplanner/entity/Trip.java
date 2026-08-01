package com.travelplanner.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "trips")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String tripName;

    @Column(nullable = false, length = 255)
    private String destinationName;

    @Column(length = 255)
    private String destinationPlaceId;

    @Column(length = 1000)
    private String destinationImageUrl;

    private Double destinationLatitude;
    private Double destinationLongitude;

    @Column(length = 2000)
    private String description;

    @Column(length = 255)
    private String selectedHotelName;

    @Column(length = 255)
    private String hotelAddress;

    @Column(length = 20)
    private String transportType;

    @Column(length = 100)
    private String plannedTransportTypes;

    @Column(length = 255)
    private String transportOrigin;

    private LocalDate travelDate;

    @Column(precision = 19, scale = 2)
    private BigDecimal transportCost;

    @Column(precision = 19, scale = 2)
    private BigDecimal hotelCost;

    private Integer travellers;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(precision = 19, scale = 2)
    private BigDecimal budget;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TripType tripType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TripStatus status;

    @Column(length = 30)
    private String paymentStatus;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User createdBy;

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (status == null) {
            status = TripStatus.PLANNED;
        }
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
