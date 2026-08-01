package com.travelplanner.payment.dto;

import com.travelplanner.entity.TripStatus;
import com.travelplanner.payment.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentCompletionResponse(
        String paymentId,
        Long tripId,
        PaymentStatus paymentStatus,
        TripStatus tripStatus,
        int bookingCount,
        BigDecimal paidAmount,
        LocalDateTime paymentTime) {
}
