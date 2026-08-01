package com.travelplanner.controller;

import com.travelplanner.dto.admin.*;
import com.travelplanner.dto.common.ApiResponse;
import com.travelplanner.payment.PaymentStatus;
import com.travelplanner.service.AdminPaymentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentController {
    private final AdminPaymentService service;
    public AdminPaymentController(AdminPaymentService service) { this.service = service; }
    @GetMapping public ResponseEntity<ApiResponse<PagedPaymentResponse>> payments(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "newest") String sort, @RequestParam(required = false) PaymentStatus status, @RequestParam(required = false) LocalDate dateFrom, @RequestParam(required = false) LocalDate dateTo, @RequestParam(required = false) String paymentMethod, @RequestParam(required = false) BigDecimal minAmount, @RequestParam(required = false) BigDecimal maxAmount, @RequestParam(required = false) String search) { return ResponseEntity.ok(ApiResponse.success("Payments retrieved successfully.", service.getPayments(page, size, sort, status, dateFrom, dateTo, paymentMethod, minAmount, maxAmount, search))); }
    @GetMapping("/analytics") public ResponseEntity<ApiResponse<AdminPaymentAnalyticsResponse>> analytics() { return ResponseEntity.ok(ApiResponse.success("Payment analytics retrieved successfully.", service.analytics())); }
    @GetMapping("/export") public ResponseEntity<String> export(@RequestParam(defaultValue = "csv") String format, @RequestParam(required = false) PaymentStatus status, @RequestParam(required = false) LocalDate dateFrom, @RequestParam(required = false) LocalDate dateTo, @RequestParam(required = false) String paymentMethod, @RequestParam(required = false) BigDecimal minAmount, @RequestParam(required = false) BigDecimal maxAmount, @RequestParam(required = false) String search) { if (!"csv".equalsIgnoreCase(format) && !"excel".equalsIgnoreCase(format)) throw new IllegalArgumentException("Export format must be csv or excel."); String filename = "payments." + ("excel".equalsIgnoreCase(format) ? "xls" : "csv"); MediaType contentType = "excel".equalsIgnoreCase(format) ? MediaType.parseMediaType("application/vnd.ms-excel") : MediaType.TEXT_PLAIN; return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"").contentType(contentType).body(service.exportCsv(status, dateFrom, dateTo, paymentMethod, minAmount, maxAmount, search)); }
    @GetMapping("/{paymentId}") public ResponseEntity<ApiResponse<AdminPaymentDetailsResponse>> payment(@PathVariable String paymentId) { return ResponseEntity.ok(ApiResponse.success("Payment retrieved successfully.", service.getPayment(paymentId))); }
}
