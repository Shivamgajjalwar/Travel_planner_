package com.travelplanner.payment.dto;
import java.math.BigDecimal;
public record CreateOrderResponse(String paymentId, String orderId, BigDecimal amount, String currency, String key) { }
