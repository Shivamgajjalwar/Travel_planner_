package com.travelplanner.mapper;

import com.travelplanner.dto.booking.BookingResponse;
import com.travelplanner.dto.booking.BookingSummary;
import com.travelplanner.entity.Booking;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
public class BookingMapper {

    public BookingResponse toBookingResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getBookingType(),
                booking.getStatus(),
                booking.getProvider(),
                booking.getTravelDate(),
                booking.getAmount(),
                booking.getCurrency(),
                booking.getTrip().getId(),
                booking.getAirline(), booking.getFlightNumber(), booking.getOrigin(), booking.getDestination(),
                booking.getDeparture(), booking.getArrival(), booking.getDuration(), booking.getEstimatedFare(),
                booking.getPassengerCount(), booking.getPaymentStatus(),
                booking.getPaymentDate() == null ? null : booking.getPaymentDate().toLocalDate(),
                booking.getPaymentMethod(), booking.getTransactionReference(),
                booking.getCreatedAt() == null ? LocalDate.now() : booking.getCreatedAt().toLocalDate()
        );
    }

    public BookingSummary toBookingSummary(BookingResponse booking) {
        return new BookingSummary(
                booking.getBookingId(),
                booking.getBookingType(),
                booking.getStatus(),
                booking.getProvider(),
                booking.getTravelDate(),
                booking.getAmount(),
                booking.getCurrency(),
                booking.getTripId()
        );
    }
}
