package com.travelplanner.controller;

import com.travelplanner.dto.booking.BookingResponse;
import com.travelplanner.dto.booking.CreateBookingRequest;
import com.travelplanner.dto.common.ApiResponse;
import com.travelplanner.service.interfaces.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            Authentication authentication, @Valid @RequestBody CreateBookingRequest request) {
        BookingResponse booking = bookingService.createBooking(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Booking created successfully.", booking));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBooking(
            Authentication authentication, @PathVariable Long id) {
        BookingResponse booking = bookingService.getBooking(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Booking fetched successfully.", booking));
    }

    @GetMapping("/user")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getUserBookings(Authentication authentication) {
        List<BookingResponse> bookings = bookingService.getBookingsByUser(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Bookings fetched successfully.", bookings));
    }

    @GetMapping("/trip/{tripId}")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getTripBookings(
            Authentication authentication, @PathVariable Long tripId) {
        List<BookingResponse> bookings = bookingService.getBookingsByTrip(authentication.getName(), tripId);
        return ResponseEntity.ok(ApiResponse.success("Trip bookings fetched successfully.", bookings));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
            Authentication authentication, @PathVariable Long id) {
        BookingResponse booking = bookingService.cancelBooking(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled successfully.", booking));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<BookingResponse>> confirmBooking(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Payment confirmed.", bookingService.confirmBooking(authentication.getName(), id)));
    }
}
