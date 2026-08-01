package com.travelplanner.service.impl;

import com.travelplanner.dto.trip.CreateTripRequest;
import com.travelplanner.dto.trip.TripResponse;
import com.travelplanner.dto.trip.UpdateTripRequest;
import com.travelplanner.dto.trip.StartTripRequest;
import com.travelplanner.dto.trip.TransportUpdateRequest;
import com.travelplanner.dto.trip.HotelUpdateRequest;
import com.travelplanner.dto.trip.ReviewTripRequest;
import com.travelplanner.entity.TripStatus;
import com.travelplanner.entity.Booking;
import com.travelplanner.constants.BookingStatus;
import com.travelplanner.constants.BookingType;
import com.travelplanner.repository.BookingRepository;
import java.math.BigDecimal;
import com.travelplanner.entity.Trip;
import com.travelplanner.entity.User;
import com.travelplanner.exception.ResourceNotFoundException;
import com.travelplanner.mapper.TripMapper;
import com.travelplanner.repository.TripRepository;
import com.travelplanner.repository.UserRepository;
import com.travelplanner.service.interfaces.TripService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final TripMapper tripMapper;
    private final BookingRepository bookingRepository;
    private final EmailService emailService;

    public TripServiceImpl(TripRepository tripRepository, UserRepository userRepository, TripMapper tripMapper, BookingRepository bookingRepository, EmailService emailService) {
        this.tripRepository = tripRepository;
        this.userRepository = userRepository;
        this.tripMapper = tripMapper;
        this.bookingRepository = bookingRepository;
        this.emailService = emailService;
    }

    @Override
    public TripResponse createTrip(String email, CreateTripRequest request) {
        validateDates(request.getStartDate(), request.getEndDate());
        User user = findUserByEmail(email);
        Trip trip = new Trip();
        applyCreateRequest(trip, request);
        trip.setCreatedBy(user);
        return tripMapper.toTripResponse(tripRepository.save(trip));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TripResponse> getMyTrips(String email) {
        User user = findUserByEmail(email);
        return tripRepository.findByCreatedByOrderByStartDateAsc(user).stream()
                .map(tripMapper::toTripResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TripResponse getTripById(String email, Long tripId) {
        return tripMapper.toTripResponse(findOwnedTrip(email, tripId));
    }

    @Override
    public TripResponse updateTrip(String email, Long tripId, UpdateTripRequest request) {
        validateDates(request.getStartDate(), request.getEndDate());
        Trip trip = findOwnedTrip(email, tripId);
        applyUpdateRequest(trip, request);
        return tripMapper.toTripResponse(tripRepository.saveAndFlush(trip));
    }

    @Override
    public TripResponse cancelTrip(String email, Long tripId) {
        Trip trip = findOwnedTrip(email, tripId);
        trip.setStatus(TripStatus.CANCELLED);
        return tripMapper.toTripResponse(tripRepository.save(trip));
    }

    @Override
    public void deleteTrip(String email, Long tripId) {
        Trip trip = findOwnedTrip(email, tripId);
        if (!bookingRepository.findByTripId(tripId).isEmpty()) {
            throw new IllegalStateException("This trip contains one or more bookings and cannot be deleted. Please cancel the trip instead.");
        }
        tripRepository.delete(trip);
    }

    @Override
    public TripResponse startTrip(String email, StartTripRequest request) {
        Trip trip = new Trip();
        trip.setCreatedBy(findUserByEmail(email));
        trip.setTripName(request.getDestinationName() + " trip");
        trip.setDestinationName(request.getDestinationName());
        trip.setDestinationPlaceId(request.getDestinationPlaceId());
        trip.setDestinationLatitude(request.getDestinationLatitude());
        trip.setDestinationLongitude(request.getDestinationLongitude());
        trip.setTravellers(1);
        trip.setStartDate(LocalDate.now());
        trip.setEndDate(LocalDate.now());
        trip.setTripType(com.travelplanner.entity.TripType.SOLO);
        trip.setStatus(TripStatus.PLANNED);
        return tripMapper.toTripResponse(tripRepository.save(trip));
    }

    @Override
    public TripResponse updateTransport(String email, Long tripId, TransportUpdateRequest request) {
        Trip trip = findOwnedTrip(email, tripId);
        trip.setTransportType(request.getTransportType().toUpperCase());
        trip.setTransportOrigin(request.getOrigin());
        trip.setTravelDate(request.getTravelDate());
        trip.setStartDate(request.getTravelDate());
        trip.setEndDate(request.getTravelDate());
        trip.setTravellers(request.getTravellers());
        trip.setTransportCost(request.getTransportCost());
        return tripMapper.toTripResponse(tripRepository.save(trip));
    }

    @Override
    public TripResponse updatePlannedTransport(String email, Long tripId, List<String> transportTypes) {
        Trip trip = findOwnedTrip(email, tripId);
        List<String> planned = transportTypes.stream().map(String::toUpperCase).filter(type -> List.of("FLIGHT", "TRAIN", "CAB", "BUS").contains(type)).distinct().toList();
        if (planned.isEmpty()) throw new IllegalArgumentException("Select at least one transport type.");
        trip.setPlannedTransportTypes(String.join(",", planned));
        return tripMapper.toTripResponse(tripRepository.save(trip));
    }

    @Override
    public TripResponse updateHotel(String email, Long tripId, HotelUpdateRequest request) {
        Trip trip = findOwnedTrip(email, tripId);
        trip.setSelectedHotelName(request.getHotelName());
        trip.setHotelAddress(request.getHotelAddress());
        trip.setHotelCost(request.getHotelCost());
        return tripMapper.toTripResponse(tripRepository.save(trip));
    }

    @Override
    public TripResponse reviewTrip(String email, Long tripId, ReviewTripRequest request) {
        Trip trip = findOwnedTrip(email, tripId);
        if (request.getBudget() != null) trip.setBudget(request.getBudget());
        return tripMapper.toTripResponse(tripRepository.save(trip));
    }

    @Override
    public TripResponse confirmTrip(String email, Long tripId) {
        Trip trip = findOwnedTrip(email, tripId);
        if (trip.getTransportType() == null || trip.getTravelDate() == null) throw new IllegalArgumentException("Select transport before confirming.");
        BookingType bookingType = BookingType.valueOf(trip.getTransportType());
        if (!bookingRepository.existsByTripIdAndBookingType(tripId, bookingType)) {
            Booking booking = new Booking();
            booking.setUser(trip.getCreatedBy());
            booking.setTrip(trip);
            booking.setBookingType(bookingType);
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setProvider("Mock provider");
            booking.setProviderBookingId("TP-" + tripId);
            booking.setTravelDate(trip.getTravelDate());
            booking.setAmount((trip.getTransportCost() == null ? BigDecimal.ZERO : trip.getTransportCost()).doubleValue());
            booking.setCurrency("INR");
            booking.setNotes("Confirmed through the booking wizard placeholder.");
            booking.setOrigin(trip.getTransportOrigin());
            booking.setDestination(trip.getDestinationName());
            booking.setPassengerCount(trip.getTravellers());
            booking.setEstimatedFare(booking.getAmount());
            booking.setPaymentStatus("PAID");
            booking.setPaymentDate(java.time.LocalDateTime.now());
            booking.setPaymentMethod("Card / UPI (placeholder)");
            Booking saved = bookingRepository.save(booking);
            emailService.sendEmail(trip.getCreatedBy().getEmail(), "Travel Planner booking confirmed", "Booking ID: " + saved.getId() + "\nTransport: " + saved.getBookingType() + "\nTravel date: " + saved.getTravelDate() + "\nOrigin: " + saved.getOrigin() + "\nDestination: " + saved.getDestination() + "\nPassengers: " + saved.getPassengerCount() + "\nPaid amount: INR " + saved.getAmount() + "\nStatus: " + saved.getStatus());
        }
        trip.setStatus(TripStatus.CONFIRMED);
        return tripMapper.toTripResponse(tripRepository.save(trip));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private Trip findOwnedTrip(String email, Long tripId) {
        User user = findUserByEmail(email);
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found."));
        if (!trip.getCreatedBy().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Trip not found.");
        }
        return trip;
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
    }

    private void applyCreateRequest(Trip trip, CreateTripRequest request) {
        trip.setTripName(request.getTripName());
        trip.setDestinationName(request.getDestinationName());
        trip.setDestinationPlaceId(request.getDestinationPlaceId());
        trip.setDestinationImageUrl(request.getDestinationImageUrl());
        trip.setDestinationLatitude(request.getDestinationLatitude());
        trip.setDestinationLongitude(request.getDestinationLongitude());
        trip.setDescription(request.getDescription());
        trip.setSelectedHotelName(request.getSelectedHotelName());
        trip.setHotelAddress(request.getHotelAddress());
        trip.setTravellers(request.getTravellers());
        trip.setStartDate(request.getStartDate());
        trip.setEndDate(request.getEndDate());
        trip.setBudget(request.getBudget());
        trip.setTripType(request.getTripType());
    }

    private void applyUpdateRequest(Trip trip, UpdateTripRequest request) {
        applyCreateRequest(trip, request);
        trip.setStatus(request.getStatus());
    }

    private void applyCreateRequest(Trip trip, UpdateTripRequest request) {
        trip.setTripName(request.getTripName());
        trip.setDestinationName(request.getDestinationName());
        trip.setDestinationPlaceId(request.getDestinationPlaceId());
        trip.setDestinationImageUrl(request.getDestinationImageUrl());
        trip.setDestinationLatitude(request.getDestinationLatitude());
        trip.setDestinationLongitude(request.getDestinationLongitude());
        trip.setDescription(request.getDescription());
        trip.setSelectedHotelName(request.getSelectedHotelName());
        trip.setHotelAddress(request.getHotelAddress());
        trip.setTravellers(request.getTravellers());
        trip.setStartDate(request.getStartDate());
        trip.setEndDate(request.getEndDate());
        trip.setBudget(request.getBudget());
        trip.setTripType(request.getTripType());
    }
}
