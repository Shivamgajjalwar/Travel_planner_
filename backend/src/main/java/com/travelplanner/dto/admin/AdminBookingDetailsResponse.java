package com.travelplanner.dto.admin;
import com.travelplanner.constants.BookingStatus;
import com.travelplanner.constants.BookingType;
import java.time.LocalDate;
import java.time.LocalDateTime;
public record AdminBookingDetailsResponse(Long id, BookingType bookingType, BookingStatus status, String traveler, String email, String tripName, String source, String destination, LocalDate travelDate, String provider, String providerBookingId, String vehicleDetails, Double amount, String currency, LocalDateTime createdDate, LocalDateTime updatedDate, boolean relatedBudget) { }
