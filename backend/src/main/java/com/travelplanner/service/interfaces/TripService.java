package com.travelplanner.service.interfaces;

import com.travelplanner.dto.trip.CreateTripRequest;
import com.travelplanner.dto.trip.TripResponse;
import com.travelplanner.dto.trip.UpdateTripRequest;
import com.travelplanner.dto.trip.StartTripRequest;
import com.travelplanner.dto.trip.TransportUpdateRequest;
import com.travelplanner.dto.trip.HotelUpdateRequest;
import com.travelplanner.dto.trip.ReviewTripRequest;

import java.util.List;

public interface TripService {
    TripResponse createTrip(String email, CreateTripRequest request);
    List<TripResponse> getMyTrips(String email);
    TripResponse getTripById(String email, Long tripId);
    TripResponse updateTrip(String email, Long tripId, UpdateTripRequest request);
    TripResponse cancelTrip(String email, Long tripId);
    void deleteTrip(String email, Long tripId);
    TripResponse startTrip(String email, StartTripRequest request);
    TripResponse updateTransport(String email, Long tripId, TransportUpdateRequest request);
    TripResponse updatePlannedTransport(String email, Long tripId, java.util.List<String> transportTypes);
    TripResponse updateHotel(String email, Long tripId, HotelUpdateRequest request);
    TripResponse reviewTrip(String email, Long tripId, ReviewTripRequest request);
    TripResponse confirmTrip(String email, Long tripId);
}
