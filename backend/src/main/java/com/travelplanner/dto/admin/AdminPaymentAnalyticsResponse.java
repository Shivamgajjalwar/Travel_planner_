package com.travelplanner.dto.admin;
import java.math.BigDecimal;
import java.util.List;
public record AdminPaymentAnalyticsResponse(BigDecimal totalRevenue, BigDecimal todayRevenue, BigDecimal thisMonthRevenue, long totalTransactions, long successfulPayments, long failedPayments, long pendingPayments, long cancelledPayments, long refundedPayments, BigDecimal averageTransactionValue, List<PaymentChartPoint> revenueByMonth, List<PaymentChartPoint> revenueByDay, List<PaymentChartPoint> statusDistribution, List<PaymentChartPoint> popularDestinations) { }
