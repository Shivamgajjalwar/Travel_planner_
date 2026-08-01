package com.travelplanner.dto.admin;
import com.travelplanner.constants.BookingStatus;
import jakarta.validation.constraints.NotNull;
public record AdminBookingStatusRequest(@NotNull BookingStatus status) { }
