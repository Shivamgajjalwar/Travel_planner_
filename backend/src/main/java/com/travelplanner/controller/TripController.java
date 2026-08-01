package com.travelplanner.controller;

import com.travelplanner.dto.common.ApiResponse;
import com.travelplanner.dto.trip.CreateTripRequest;
import com.travelplanner.dto.trip.TripResponse;
import com.travelplanner.dto.trip.UpdateTripRequest;
import com.travelplanner.dto.trip.StartTripRequest;
import com.travelplanner.dto.trip.TransportUpdateRequest;
import com.travelplanner.dto.trip.PlannedTransportRequest;
import com.travelplanner.dto.trip.HotelUpdateRequest;
import com.travelplanner.dto.trip.ReviewTripRequest;
import com.travelplanner.service.interfaces.TripService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TripResponse>> createTrip(Authentication authentication,
                                                                  @Valid @RequestBody CreateTripRequest request) {
        TripResponse trip = tripService.createTrip(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Trip created successfully.", trip));
    }

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<TripResponse>> startTrip(Authentication authentication, @Valid @RequestBody StartTripRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Trip draft started.", tripService.startTrip(authentication.getName(), request)));
    }

    @PutMapping("/{id}/transport")
    public ResponseEntity<ApiResponse<TripResponse>> updateTransport(Authentication authentication, @PathVariable Long id, @Valid @RequestBody TransportUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Transport saved.", tripService.updateTransport(authentication.getName(), id, request)));
    }

    @PatchMapping("/{id}/planned-transport")
    public ResponseEntity<ApiResponse<TripResponse>> updatePlannedTransport(Authentication authentication, @PathVariable Long id, @Valid @RequestBody PlannedTransportRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Planned transport updated.", tripService.updatePlannedTransport(authentication.getName(), id, request.getTransportTypes())));
    }

    @PutMapping("/{id}/hotel")
    public ResponseEntity<ApiResponse<TripResponse>> updateHotel(Authentication authentication, @PathVariable Long id, @Valid @RequestBody HotelUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Hotel saved.", tripService.updateHotel(authentication.getName(), id, request)));
    }

    @PutMapping("/{id}/review")
    public ResponseEntity<ApiResponse<TripResponse>> reviewTrip(Authentication authentication, @PathVariable Long id, @Valid @RequestBody ReviewTripRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Trip review saved.", tripService.reviewTrip(authentication.getName(), id, request)));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<TripResponse>> confirmTrip(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Booking confirmed.", tripService.confirmTrip(authentication.getName(), id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TripResponse>>> getMyTrips(Authentication authentication) {
        List<TripResponse> trips = tripService.getMyTrips(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Trips fetched successfully.", trips));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TripResponse>> getTripById(Authentication authentication, @PathVariable Long id) {
        TripResponse trip = tripService.getTripById(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Trip fetched successfully.", trip));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TripResponse>> updateTrip(Authentication authentication, @PathVariable Long id,
                                                                  @Valid @RequestBody UpdateTripRequest request) {
        TripResponse trip = tripService.updateTrip(authentication.getName(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Trip updated successfully.", trip));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<TripResponse>> cancelTrip(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Trip cancelled.", tripService.cancelTrip(authentication.getName(), id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTrip(Authentication authentication, @PathVariable Long id) {
        tripService.deleteTrip(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Trip deleted successfully.", null));
    }
}
