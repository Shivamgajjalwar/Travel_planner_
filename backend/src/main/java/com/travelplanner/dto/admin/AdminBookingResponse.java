package com.travelplanner.dto.admin;
import com.travelplanner.constants.BookingStatus;
import com.travelplanner.constants.BookingType;
import java.time.LocalDate;
import java.time.LocalDateTime;
public record AdminBookingResponse(Long id, BookingType bookingType, String userName, String tripName, String source, String destination, LocalDate travelDate, BookingStatus status, LocalDateTime createdDate) { }
