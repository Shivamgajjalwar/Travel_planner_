package com.travelplanner.payment.dto;
import jakarta.validation.constraints.NotBlank;
public record VerifyPaymentRequest(@NotBlank String paymentId, @NotBlank String orderId, @NotBlank String razorpayPaymentId, @NotBlank String razorpaySignature) { }
