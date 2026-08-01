package com.travelplanner.controller;

import com.travelplanner.dto.common.ApiResponse;
import com.travelplanner.integration.flight.FlightIntegrationService;
import com.travelplanner.integration.flight.dto.FlightOption;
import com.travelplanner.integration.flight.dto.FlightSearchRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/flights")
public class FlightController {
    private final FlightIntegrationService flightIntegrationService;
    public FlightController(FlightIntegrationService flightIntegrationService) { this.flightIntegrationService = flightIntegrationService; }
    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<FlightOption>>> search(@Valid @RequestBody FlightSearchRequest request) {
        var searchResponse = flightIntegrationService.searchFlights(request);
        List<FlightOption> flights = searchResponse.getFlights();
        String message = flights.isEmpty() ? "No flights found" : "Flights found";
        return ResponseEntity.ok(ApiResponse.success(message, searchResponse.getMessage(), flights));
    }
}
