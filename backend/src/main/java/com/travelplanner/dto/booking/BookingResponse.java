package com.travelplanner.dto.booking;

import com.travelplanner.constants.BookingStatus;
import com.travelplanner.constants.BookingType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class BookingResponse {
    private final Long bookingId;
    private final BookingType bookingType;
    private final BookingStatus status;
    private final String provider;
    private final LocalDate travelDate;
    private final Double amount;
    private final String currency;
    private final Long tripId;
    private final String airline;
    private final String flightNumber;
    private final String origin;
    private final String destination;
    private final String departure;
    private final String arrival;
    private final String duration;
    private final Double estimatedFare;
    private final Integer passengerCount;
    private final String paymentStatus;
    private final LocalDate paymentDate;
    private final String paymentMethod;
    private final String transactionReference;
    private final LocalDate createdDate;
}
