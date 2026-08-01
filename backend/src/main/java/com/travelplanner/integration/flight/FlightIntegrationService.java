package com.travelplanner.integration.flight;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import com.travelplanner.integration.flight.dto.AviationstackFlight;
import com.travelplanner.integration.flight.dto.AviationstackResponse;
import com.travelplanner.integration.flight.dto.FlightOption;
import com.travelplanner.integration.flight.dto.FlightSearchRequest;
import com.travelplanner.integration.flight.dto.FlightSearchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class FlightIntegrationService {
    private static final Logger log = LoggerFactory.getLogger(FlightIntegrationService.class);
    private static final String DATE_FILTERING_FALLBACK_MESSAGE =
            "Showing the latest available flights for this route because date-based filtering is unavailable on the Aviationstack free plan.";
    private final AviationstackClient client;
    private final FlightMapper mapper;
    public FlightIntegrationService(AviationstackClient client, FlightMapper mapper) { this.client = client; this.mapper = mapper; }
    public FlightSearchResponse searchFlights(FlightSearchRequest request) {
        log.info("Flight search requested: origin={}, destination={}, requestedDate={}, passengers={}", request.getOrigin(), request.getDestination(), request.getTravelDate(), request.getPassengers());
        AviationstackResponse response = client.searchFlights(request);
        List<AviationstackFlight> availableFlights = response == null || response.getData() == null
                ? Collections.emptyList()
                : response.getData();
        List<AviationstackFlight> dateMatchedFlights = availableFlights.stream()
                .filter(flight -> matchesRequestedDate(flight, request.getTravelDate()))
                .toList();
        boolean usedDateFallback = !availableFlights.isEmpty() && dateMatchedFlights.isEmpty();
        List<AviationstackFlight> flightsToReturn = usedDateFallback ? availableFlights : dateMatchedFlights;
        List<FlightOption> flights = flightsToReturn.stream().map(mapper::toFlightOption).toList();
        String message = usedDateFallback ? DATE_FILTERING_FALLBACK_MESSAGE : null;

        log.info("Aviationstack provider returned {} flights; requestedDate={}, filteredFlights={}, dateFallbackUsed={}",
                availableFlights.size(), request.getTravelDate(), flights.size(), usedDateFallback);
        return new FlightSearchResponse(flights, message);
    }

    private boolean matchesRequestedDate(AviationstackFlight flight, LocalDate requestedDate) {
        return requestedDate != null && requestedDate.toString().equals(flight.getFlight_date());
    }
}
