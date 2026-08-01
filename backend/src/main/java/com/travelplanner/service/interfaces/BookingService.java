package com.travelplanner.service.interfaces;

import com.travelplanner.dto.booking.BookingResponse;
import com.travelplanner.dto.booking.CreateBookingRequest;

import java.util.List;

public interface BookingService {
    BookingResponse createBooking(String email, CreateBookingRequest request);
    BookingResponse getBooking(String email, Long bookingId);
    List<BookingResponse> getBookingsByTrip(String email, Long tripId);
    List<BookingResponse> getBookingsByUser(String email);
    BookingResponse cancelBooking(String email, Long bookingId);
    BookingResponse confirmBooking(String email, Long bookingId);
}
