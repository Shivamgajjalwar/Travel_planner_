package com.travelplanner.integration.flight;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import com.travelplanner.integration.flight.dto.AviationstackFlight;
import com.travelplanner.integration.flight.dto.FlightOption;
import org.springframework.stereotype.Component;

@Component
public class FlightMapper {
    public FlightOption toFlightOption(AviationstackFlight source) {
        return FlightOption.builder()
                .flightNumber(first(source.getFlight() == null ? null : source.getFlight().getIata(), source.getFlight() == null ? null : source.getFlight().getNumber()))
                .airline(source.getAirline() == null ? "Unknown airline" : source.getAirline().getName())
                .origin(source.getDeparture() == null ? null : first(source.getDeparture().getIata(), source.getDeparture().getAirport()))
                .destination(source.getArrival() == null ? null : first(source.getArrival().getIata(), source.getArrival().getAirport()))
                .departureTime(source.getDeparture() == null ? null : source.getDeparture().getScheduled())
                .arrivalTime(source.getArrival() == null ? null : source.getArrival().getScheduled())
                .duration(duration(source))
                .price(estimatedFare(source)).currency("INR").transportType("FLIGHT").availability("CHECK_AVAILABILITY")
                .build();
    }

    private String duration(AviationstackFlight source) {
        if (source.getDeparture() == null || source.getArrival() == null) return "Not available";
        try {
            Duration value = Duration.between(OffsetDateTime.parse(source.getDeparture().getScheduled()), OffsetDateTime.parse(source.getArrival().getScheduled()));
            if (value.isNegative()) return "Not available";
            return "%dh %02dm".formatted(value.toHours(), value.toMinutesPart());
        } catch (DateTimeParseException | NullPointerException exception) { return "Not available"; }
    }

    // Aviationstack does not provide ticket prices. Keep this deterministic and explicitly estimated in the UI.
    private double estimatedFare(AviationstackFlight source) {
        String seed = String.join("|", Optional.ofNullable(source.getFlight()).map(AviationstackFlight.Flight::getIata).orElse(""),
                Optional.ofNullable(source.getDeparture()).map(AviationstackFlight.Airport::getIata).orElse(""),
                Optional.ofNullable(source.getArrival()).map(AviationstackFlight.Airport::getIata).orElse(""),
                Optional.ofNullable(source.getFlight_date()).orElse(""));
        return 3500 + Math.floorMod(seed.hashCode(), 9500);
    }
    private String first(String primary, String fallback) { return Optional.ofNullable(primary).filter(value -> !value.isBlank()).orElse(fallback); }
}
