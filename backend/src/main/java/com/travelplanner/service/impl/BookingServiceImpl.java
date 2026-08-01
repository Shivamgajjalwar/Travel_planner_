package com.travelplanner.service.impl;

import com.travelplanner.constants.BookingStatus;
import com.travelplanner.dto.booking.BookingResponse;
import com.travelplanner.dto.booking.CreateBookingRequest;
import com.travelplanner.entity.Booking;
import com.travelplanner.entity.Trip;
import com.travelplanner.entity.User;
import com.travelplanner.exception.ResourceNotFoundException;
import com.travelplanner.mapper.BookingMapper;
import com.travelplanner.repository.BookingRepository;
import com.travelplanner.repository.TripRepository;
import com.travelplanner.repository.UserRepository;
import com.travelplanner.service.interfaces.BookingService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final BookingMapper bookingMapper;
    private final EmailService emailService;

    public BookingServiceImpl(BookingRepository bookingRepository, UserRepository userRepository,
                              TripRepository tripRepository, BookingMapper bookingMapper, EmailService emailService) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.tripRepository = tripRepository;
        this.bookingMapper = bookingMapper;
        this.emailService = emailService;
    }

    @Override
    public BookingResponse createBooking(String email, CreateBookingRequest request) {
        User user = findUserByEmail(email);
        Trip trip = findTrip(request.getTripId());
        requireTripAccess(user, trip);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setTrip(trip);
        booking.setBookingType(request.getBookingType());
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
        booking.setProvider(request.getProvider());
        booking.setProviderBookingId(request.getProviderBookingId());
        booking.setBookingDate(LocalDate.now());
        booking.setTravelDate(request.getTravelDate());
        booking.setAmount(request.getAmount());
        booking.setCurrency(request.getCurrency());
        booking.setNotes(request.getNotes());
        booking.setAirline(request.getAirline());
        booking.setFlightNumber(request.getFlightNumber());
        booking.setOrigin(request.getOrigin());
        booking.setDestination(request.getDestination());
        booking.setDeparture(request.getDeparture());
        booking.setArrival(request.getArrival());
        booking.setDuration(request.getDuration());
        booking.setEstimatedFare(request.getEstimatedFare());
        booking.setPassengerCount(request.getPassengerCount() == null ? 1 : request.getPassengerCount());
        booking.setPaymentStatus("PENDING");
        return bookingMapper.toBookingResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBooking(String email, Long bookingId) {
        User user = findUserByEmail(email);
        return bookingMapper.toBookingResponse(findAccessibleBooking(user, bookingId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByTrip(String email, Long tripId) {
        User user = findUserByEmail(email);
        Trip trip = findTrip(tripId);
        requireTripAccess(user, trip);
        return bookingRepository.findByTripId(tripId).stream()
                .filter(booking -> isAdmin(user) || booking.getUser().getId().equals(user.getId()))
                .map(bookingMapper::toBookingResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByUser(String email) {
        User user = findUserByEmail(email);
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(user.getId().longValue()).stream()
                .map(bookingMapper::toBookingResponse)
                .toList();
    }

    @Override
    public BookingResponse cancelBooking(String email, Long bookingId) {
        User user = findUserByEmail(email);
        Booking booking = findAccessibleBooking(user, bookingId);
        if (booking.getStatus() != BookingStatus.CONFIRMED) throw new IllegalStateException("Only confirmed bookings can be cancelled.");
        booking.setStatus(BookingStatus.CANCELLED);
        return bookingMapper.toBookingResponse(bookingRepository.save(booking));
    }

    @Override
    public BookingResponse confirmBooking(String email, Long bookingId) {
        User user = findUserByEmail(email);
        Booking booking = findAccessibleBooking(user, bookingId);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaymentStatus("PAID");
        booking.setPaymentDate(LocalDateTime.now());
        booking.setPaymentMethod("Card / UPI (placeholder)");
        booking.setTransactionReference("TP-" + booking.getId() + "-" + System.currentTimeMillis());
        Booking saved = bookingRepository.save(booking);
        emailService.sendEmail(user.getEmail(), "Travel Planner booking confirmed", "Booking ID: " + saved.getId() + "\nTransport: " + saved.getBookingType() + "\nTravel date: " + saved.getTravelDate() + "\nOrigin: " + saved.getOrigin() + "\nDestination: " + saved.getDestination() + "\nPassengers: " + saved.getPassengerCount() + "\nPaid amount: INR " + saved.getAmount() + "\nStatus: " + saved.getStatus());
        return bookingMapper.toBookingResponse(saved);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private Trip findTrip(Long tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found."));
    }

    private Booking findAccessibleBooking(User user, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (!isAdmin(user) && !booking.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not allowed to access this booking.");
        }
        return booking;
    }

    private void requireTripAccess(User user, Trip trip) {
        if (!isAdmin(user) && !trip.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not allowed to access this trip's bookings.");
        }
    }

    private boolean isAdmin(User user) {
        return user.getRole() != null && user.getRole().name().equals("ADMIN");
    }
}
