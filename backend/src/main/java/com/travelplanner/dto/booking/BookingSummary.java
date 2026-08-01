package com.travelplanner.dto.booking;

import com.travelplanner.constants.BookingStatus;
import com.travelplanner.constants.BookingType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class BookingSummary {
    private final Long bookingId;
    private final BookingType bookingType;
    private final BookingStatus status;
    private final String provider;
    private final LocalDate travelDate;
    private final Double amount;
    private final String currency;
    private final Long tripId;
}
