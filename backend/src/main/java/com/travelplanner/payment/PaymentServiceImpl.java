package com.travelplanner.payment;

import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.travelplanner.constants.BookingStatus;
import com.travelplanner.entity.Booking;
import com.travelplanner.entity.Trip;
import com.travelplanner.entity.TripStatus;
import com.travelplanner.entity.User;
import com.travelplanner.exception.ResourceNotFoundException;
import com.travelplanner.payment.dto.CreateOrderRequest;
import com.travelplanner.payment.dto.CreateOrderResponse;
import com.travelplanner.payment.dto.PaymentCompletionResponse;
import com.travelplanner.payment.dto.ReceiptResponse;
import com.travelplanner.payment.dto.VerifyPaymentRequest;
import com.travelplanner.repository.BookingRepository;
import com.travelplanner.repository.TripRepository;
import com.travelplanner.repository.UserRepository;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {
    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository payments;
    private final UserRepository users;
    private final TripRepository trips;
    private final BookingRepository bookings;
    private final ReceiptPdfService receiptPdfService;
    private final RazorpayClient razorpay;
    private final String key;
    private final String secret;

    public PaymentServiceImpl(PaymentRepository payments, UserRepository users, TripRepository trips,
                              BookingRepository bookings, ReceiptPdfService receiptPdfService, RazorpayClient razorpay,
                              @Value("${razorpay.key.id}") String key,
                              @Value("${razorpay.key.secret}") String secret) {
        this.payments = payments;
        this.users = users;
        this.trips = trips;
        this.bookings = bookings;
        this.receiptPdfService = receiptPdfService;
        this.razorpay = razorpay;
        this.key = key;
        this.secret = secret;
    }

    @Override
    public CreateOrderResponse createOrder(String email, CreateOrderRequest request) {
        User user = user(email);
        try {
            String currency = request.getCurrency().toUpperCase(Locale.ROOT);
            String paymentId = "PAY-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(Locale.ROOT);
            JSONObject data = new JSONObject();
            data.put("amount", toSubunits(request.getAmount()));
            data.put("currency", currency);
            data.put("receipt", paymentId);
            Order order = razorpay.orders.create(data);
            com.travelplanner.payment.Payment payment = new com.travelplanner.payment.Payment();
            payment.setPaymentId(paymentId);
            payment.setOrderId(order.get("id"));
            payment.setTripId(request.getTripId());
            payment.setUserId(user.getId().longValue());
            payment.setAmount(request.getAmount());
            payment.setCurrency(currency);
            payment.setStatus(PaymentStatus.PENDING);
            payments.save(payment);
            return new CreateOrderResponse(paymentId, payment.getOrderId(), payment.getAmount(), currency, key);
        } catch (RazorpayException ex) {
            throw new IllegalStateException("Unable to create Razorpay order.", ex);
        }
    }

    @Override
    @Transactional
    public PaymentCompletionResponse verifyPayment(String email, VerifyPaymentRequest request) {
        com.travelplanner.payment.Payment payment = payments.findByPaymentId(request.paymentId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found."));
        User user = user(email);
        if (!payment.getUserId().equals(user.getId().longValue())) {
            throw new org.springframework.security.access.AccessDeniedException("You are not allowed to verify this payment.");
        }
        if (!payment.getOrderId().equals(request.orderId())) {
            throw new IllegalArgumentException("Payment order does not match.");
        }
        if (payment.getStatus() == PaymentStatus.CANCELLED) {
            throw new IllegalStateException("A cancelled payment cannot be verified.");
        }

        Trip trip = trips.findById(payment.getTripId())
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found for this payment."));
        if (!trip.getCreatedBy().getId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("You are not allowed to update this trip.");
        }
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            List<Booking> tripBookings = bookings.findByTripId(payment.getTripId());
            ensureReceipt(payment, trip, user, tripBookings);
            return completionResponse(payment, trip, tripBookings.size());
        }

        try {
            verifyRazorpayPayment(payment, request);
            Payment razorpayPayment = razorpay.payments.fetch(request.razorpayPaymentId());
            if (((Number) razorpayPayment.get("amount")).longValue() != toSubunits(payment.getAmount())) {
                throw new IllegalArgumentException("Payment amount does not match the expected amount.");
            }
            String paymentMethod = razorpayPayment.get("method");
            completePayment(payment, trip, request, paymentMethod);
            List<Booking> tripBookings = bookings.findByTripId(payment.getTripId());
            completeBookings(tripBookings, paymentMethod, request.razorpayPaymentId());
            generateReceipt(payment, trip, user, tripBookings);
            bookings.saveAll(tripBookings);
            payments.save(payment);
            trips.save(trip);
            log.info("Payment verified and completed: paymentId={}, tripId={}, userId={}, verificationTime={}",
                    payment.getPaymentId(), trip.getId(), user.getId(), payment.getUpdatedAt());
            return completionResponse(payment, trip, tripBookings.size());
        } catch (RazorpayException ex) {
            throw new IllegalArgumentException("Unable to validate Razorpay payment details.", ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.travelplanner.payment.Payment> getUserPayments(String email) {
        return payments.findByUserIdOrderByCreatedAtDesc(user(email).getId().longValue());
    }

    @Override
    @Transactional(readOnly = true)
    public ReceiptResponse getReceipt(String email, String paymentId) {
        com.travelplanner.payment.Payment payment = paymentForReceipt(email, paymentId);
        Trip trip = trips.findById(payment.getTripId()).orElseThrow(() -> new ResourceNotFoundException("Trip not found for this payment."));
        User owner = users.findById(payment.getUserId().intValue()).orElseThrow(() -> new ResourceNotFoundException("Payment owner not found."));
        return receiptResponse(payment, trip, owner, bookings.findByTripId(payment.getTripId()));
    }

    @Override
    @Transactional(readOnly = true)
    public ReceiptDocument downloadReceipt(String email, String paymentId) {
        com.travelplanner.payment.Payment payment = paymentForReceipt(email, paymentId);
        return new ReceiptDocument(receiptPdfService.read(payment.getReceiptFilePath()), payment.getReceiptNumber() + ".pdf");
    }

    private void verifyRazorpayPayment(com.travelplanner.payment.Payment payment, VerifyPaymentRequest request) throws RazorpayException {
        JSONObject attributes = new JSONObject();
        attributes.put("razorpay_order_id", request.orderId());
        attributes.put("razorpay_payment_id", request.razorpayPaymentId());
        attributes.put("razorpay_signature", request.razorpaySignature());
        if (!Utils.verifyPaymentSignature(attributes, secret)) {
            throw new IllegalArgumentException("Invalid Razorpay payment signature.");
        }
        Order razorpayOrder = razorpay.orders.fetch(payment.getOrderId());
        long actualAmount = ((Number) razorpayOrder.get("amount")).longValue();
        if (actualAmount != toSubunits(payment.getAmount())) {
            throw new IllegalArgumentException("Payment amount does not match the Razorpay order.");
        }
    }

    private void completePayment(com.travelplanner.payment.Payment payment, Trip trip, VerifyPaymentRequest request, String paymentMethod) {
        payment.setRazorpayPaymentId(request.razorpayPaymentId());
        payment.setRazorpaySignature(request.razorpaySignature());
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setUpdatedAt(LocalDateTime.now());
        trip.setPaymentStatus("PAID");
        trip.setStatus(TripStatus.CONFIRMED);
        trip.setUpdatedAt(LocalDateTime.now());
    }

    private void completeBookings(List<Booking> tripBookings, String paymentMethod, String razorpayPaymentId) {
        LocalDateTime paymentTime = LocalDateTime.now();
        tripBookings.forEach(booking -> {
            booking.setPaymentStatus("PAID");
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setPaymentDate(paymentTime);
            booking.setPaymentMethod(paymentMethod);
            booking.setTransactionReference(razorpayPaymentId);
            booking.setUpdatedAt(paymentTime);
        });
    }

    private PaymentCompletionResponse completionResponse(com.travelplanner.payment.Payment payment, Trip trip, int bookingCount) {
        return new PaymentCompletionResponse(payment.getPaymentId(), payment.getTripId(), payment.getStatus(),
                trip.getStatus(), bookingCount, payment.getAmount(), payment.getUpdatedAt());
    }

    private void ensureReceipt(com.travelplanner.payment.Payment payment, Trip trip, User owner, List<Booking> tripBookings) {
        if (payment.getReceiptNumber() == null || payment.getReceiptFilePath() == null) {
            generateReceipt(payment, trip, owner, tripBookings);
            payments.save(payment);
        }
    }

    private void generateReceipt(com.travelplanner.payment.Payment payment, Trip trip, User owner, List<Booking> tripBookings) {
        if (payment.getReceiptNumber() == null) payment.setReceiptNumber(nextReceiptNumber());
        ReceiptResponse receipt = receiptResponse(payment, trip, owner, tripBookings);
        String receiptFilePath = receiptPdfService.generate(receipt);
        payment.setReceiptFilePath(receiptFilePath);
        receiptPdfService.deleteOnTransactionRollback(receiptFilePath);
    }

    private synchronized String nextReceiptNumber() {
        String prefix = "RCP-" + java.time.LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        return prefix + String.format("%06d", payments.countByReceiptNumberStartingWith(prefix) + 1);
    }

    private ReceiptResponse receiptResponse(com.travelplanner.payment.Payment payment, Trip trip, User owner, List<Booking> tripBookings) {
        List<Booking> hotelBookings = tripBookings.stream().filter(booking -> booking.getBookingType() == com.travelplanner.constants.BookingType.HOTEL).toList();
        List<Booking> transportBookings = tripBookings.stream().filter(booking -> booking.getBookingType() != com.travelplanner.constants.BookingType.HOTEL).toList();
        String bookingSummary = tripBookings.size() + " confirmed booking(s)";
        String hotelSummary = hotelBookings.isEmpty() ? (trip.getSelectedHotelName() == null ? "No hotel booking" : trip.getSelectedHotelName()) : bookingSummary(hotelBookings);
        String transportSummary = transportBookings.isEmpty() ? "No transport booking" : bookingSummary(transportBookings);
        return new ReceiptResponse(payment.getReceiptNumber(), payment.getPaymentId(), payment.getTripId(), owner.getName(), owner.getEmail(),
                payment.getAmount(), payment.getCurrency(), payment.getPaymentMethod(), payment.getUpdatedAt(), bookingSummary, hotelSummary, transportSummary);
    }

    private String bookingSummary(List<Booking> bookings) {
        return bookings.stream().map(booking -> booking.getBookingType() + " - " + (booking.getProvider() == null ? "Travel Planner" : booking.getProvider()))
                .collect(java.util.stream.Collectors.joining("; "));
    }

    private com.travelplanner.payment.Payment paymentForReceipt(String email, String paymentId) {
        com.travelplanner.payment.Payment payment = payments.findByPaymentId(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found."));
        User requester = user(email);
        boolean owner = payment.getUserId().equals(requester.getId().longValue());
        boolean admin = requester.getRole() == com.travelplanner.entity.Role.ADMIN;
        if (!owner && !admin) throw new org.springframework.security.access.AccessDeniedException("You are not allowed to access this receipt.");
        if (payment.getStatus() != PaymentStatus.SUCCESS) throw new ResourceNotFoundException("Receipt not found.");
        return payment;
    }

    private long toSubunits(BigDecimal amount) {
        return amount.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    private User user(String email) {
        return users.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }
}
