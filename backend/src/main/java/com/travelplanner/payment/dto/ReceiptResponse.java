package com.travelplanner.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReceiptResponse(
        String receiptNumber,
        String paymentId,
        Long tripId,
        String userName,
        String email,
        BigDecimal amount,
        String currency,
        String paymentMethod,
        LocalDateTime paymentDate,
        String bookingSummary,
        String hotelSummary,
        String transportSummary) {
}
