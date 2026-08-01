package com.travelplanner.dto.admin;
import com.travelplanner.entity.TripStatus;
import com.travelplanner.payment.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record AdminPaymentResponse(String receiptNumber, String paymentId, String userName, String userEmail, Long tripId, String destination, BigDecimal amount, String currency, String paymentMethod, PaymentStatus paymentStatus, TripStatus tripStatus, LocalDateTime paymentDate) { }
