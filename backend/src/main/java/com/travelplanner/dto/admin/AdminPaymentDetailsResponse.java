package com.travelplanner.dto.admin;
import com.travelplanner.payment.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
public record AdminPaymentDetailsResponse(AdminPaymentResponse payment, String tripName, String hotelName, String receiptFilePath, List<String> transportBookings, String hotelBooking, List<String> timeline) { }
