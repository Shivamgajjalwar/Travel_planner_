package com.travelplanner.service;

import com.travelplanner.constants.BookingType;
import com.travelplanner.dto.admin.*;
import com.travelplanner.entity.Booking;
import com.travelplanner.entity.Trip;
import com.travelplanner.entity.User;
import com.travelplanner.exception.ResourceNotFoundException;
import com.travelplanner.payment.Payment;
import com.travelplanner.payment.PaymentRepository;
import com.travelplanner.payment.PaymentStatus;
import com.travelplanner.repository.BookingRepository;
import com.travelplanner.repository.TripRepository;
import com.travelplanner.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AdminPaymentService {
    private final PaymentRepository payments;
    private final UserRepository users;
    private final TripRepository trips;
    private final BookingRepository bookings;

    public AdminPaymentService(PaymentRepository payments, UserRepository users, TripRepository trips, BookingRepository bookings) {
        this.payments = payments;
        this.users = users;
        this.trips = trips;
        this.bookings = bookings;
    }

    public PagedPaymentResponse getPayments(int page, int size, String sort, PaymentStatus status, LocalDate dateFrom, LocalDate dateTo, String paymentMethod, BigDecimal minAmount, BigDecimal maxAmount, String search) {
        if (minAmount != null && minAmount.signum() < 0 || maxAmount != null && maxAmount.signum() < 0 || minAmount != null && maxAmount != null && minAmount.compareTo(maxAmount) > 0) throw new IllegalArgumentException("Invalid payment amount range.");
        Page<Payment> result = payments.findAdminPayments(status, blank(paymentMethod), dateFrom == null ? null : dateFrom.atStartOfDay(), dateTo == null ? null : dateTo.plusDays(1).atStartOfDay(), minAmount, maxAmount, blank(search), PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), sort(sort)));
        return new PagedPaymentResponse(result.getContent().stream().map(this::response).toList(), result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(), result.isFirst(), result.isLast());
    }

    public AdminPaymentDetailsResponse getPayment(String paymentId) {
        Payment payment = payment(paymentId); AdminPaymentResponse summary = response(payment); Trip trip = trip(payment);
        List<Booking> tripBookings = bookings.findByTripId(payment.getTripId());
        List<String> transport = tripBookings.stream().filter(b -> b.getBookingType() != BookingType.HOTEL).map(this::bookingText).toList();
        String hotel = tripBookings.stream().filter(b -> b.getBookingType() == BookingType.HOTEL).findFirst().map(this::bookingText).orElse(trip.getSelectedHotelName());
        List<String> timeline = List.of("Order created: " + payment.getCreatedAt(), "Payment status: " + payment.getStatus(), "Last updated: " + payment.getUpdatedAt(), "Receipt: " + (payment.getReceiptNumber() == null ? "Pending" : payment.getReceiptNumber()));
        return new AdminPaymentDetailsResponse(summary, trip.getTripName(), trip.getSelectedHotelName(), payment.getReceiptFilePath(), transport, hotel, timeline);
    }

    public AdminPaymentAnalyticsResponse analytics() {
        List<Payment> all = payments.findAll(); List<Payment> success = all.stream().filter(p -> p.getStatus() == PaymentStatus.SUCCESS).toList(); LocalDateTime now = LocalDateTime.now();
        BigDecimal total = sum(success); BigDecimal today = sum(success.stream().filter(p -> p.getUpdatedAt().toLocalDate().equals(now.toLocalDate())).toList()); BigDecimal month = sum(success.stream().filter(p -> YearMonth.from(p.getUpdatedAt()).equals(YearMonth.from(now))).toList());
        Map<PaymentStatus, Long> counts = all.stream().collect(Collectors.groupingBy(Payment::getStatus, () -> new EnumMap<>(PaymentStatus.class), Collectors.counting()));
        List<PaymentChartPoint> byMonth = java.util.stream.IntStream.rangeClosed(0, 11).mapToObj(i -> YearMonth.from(now).minusMonths(11 - i)).map(m -> new PaymentChartPoint(m.toString(), sum(success.stream().filter(p -> YearMonth.from(p.getUpdatedAt()).equals(m)).toList()))).toList();
        List<PaymentChartPoint> byDay = java.util.stream.IntStream.rangeClosed(0, 29).mapToObj(i -> now.toLocalDate().minusDays(29 - i)).map(day -> new PaymentChartPoint(day.toString(), sum(success.stream().filter(p -> p.getUpdatedAt().toLocalDate().equals(day)).toList()))).toList();
        List<PaymentChartPoint> statusChart = java.util.Arrays.stream(PaymentStatus.values()).map(s -> new PaymentChartPoint(s.name(), BigDecimal.valueOf(counts.getOrDefault(s, 0L)))).toList();
        List<PaymentChartPoint> destinations = success.stream().collect(Collectors.groupingBy(p -> trip(p).getDestinationName(), Collectors.mapping(Payment::getAmount, Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)))).entrySet().stream().sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()).limit(5).map(e -> new PaymentChartPoint(e.getKey(), e.getValue())).toList();
        return new AdminPaymentAnalyticsResponse(total, today, month, all.size(), counts.getOrDefault(PaymentStatus.SUCCESS, 0L), counts.getOrDefault(PaymentStatus.FAILED, 0L), counts.getOrDefault(PaymentStatus.PENDING, 0L), counts.getOrDefault(PaymentStatus.CANCELLED, 0L), counts.getOrDefault(PaymentStatus.REFUNDED, 0L), success.isEmpty() ? BigDecimal.ZERO : total.divide(BigDecimal.valueOf(success.size()), 2, RoundingMode.HALF_UP), byMonth, byDay, statusChart, destinations);
    }

    public String exportCsv(PaymentStatus status, LocalDate dateFrom, LocalDate dateTo, String paymentMethod, BigDecimal minAmount, BigDecimal maxAmount, String search) {
        PagedPaymentResponse result = getPayments(0, 100, "newest", status, dateFrom, dateTo, paymentMethod, minAmount, maxAmount, search);
        String header = "Receipt Number,Payment ID,User Name,User Email,Trip ID,Destination,Amount,Currency,Payment Method,Payment Status,Trip Status,Payment Date\n";
        return header + result.content().stream().map(this::csv).collect(Collectors.joining("\n"));
    }

    private AdminPaymentResponse response(Payment payment) { User user = users.findById(payment.getUserId().intValue()).orElseThrow(() -> new ResourceNotFoundException("Payment user not found.")); Trip trip = trip(payment); return new AdminPaymentResponse(payment.getReceiptNumber(), payment.getPaymentId(), user.getName(), user.getEmail(), payment.getTripId(), trip.getDestinationName(), payment.getAmount(), payment.getCurrency(), payment.getPaymentMethod(), payment.getStatus(), trip.getStatus(), payment.getUpdatedAt()); }
    private Trip trip(Payment payment) { return trips.findById(payment.getTripId()).orElseThrow(() -> new ResourceNotFoundException("Trip not found for payment.")); }
    private Payment payment(String paymentId) { return payments.findByPaymentId(paymentId).orElseThrow(() -> new ResourceNotFoundException("Payment not found.")); }
    private Sort sort(String sort) { return "oldest".equalsIgnoreCase(sort) ? Sort.by("updatedAt").ascending() : Sort.by("updatedAt").descending(); }
    private String blank(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private BigDecimal sum(List<Payment> values) { return values.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add); }
    private String bookingText(Booking booking) { return booking.getBookingType() + " · " + (booking.getProvider() == null ? "Travel Planner" : booking.getProvider()) + " · " + booking.getStatus(); }
    private String csv(AdminPaymentResponse payment) { return List.of(payment.receiptNumber(), payment.paymentId(), payment.userName(), payment.userEmail(), String.valueOf(payment.tripId()), payment.destination(), String.valueOf(payment.amount()), payment.currency(), payment.paymentMethod(), String.valueOf(payment.paymentStatus()), String.valueOf(payment.tripStatus()), String.valueOf(payment.paymentDate())).stream().map(this::escape).collect(Collectors.joining(",")); }
    private String escape(String value) { return '"' + (value == null ? "" : value.replace("\"", "\"\"")) + '"'; }
}
