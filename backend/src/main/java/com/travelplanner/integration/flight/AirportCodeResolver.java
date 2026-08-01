package com.travelplanner.integration.flight;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

/**
 * Resolves supported Indian city names to IATA airport codes without relying on
 * an external provider endpoint.
 */
@Component
public class AirportCodeResolver {
    private static final String UNSUPPORTED_LOCATION_MESSAGE =
            "Unsupported origin or destination. Please enter a supported city or a valid IATA airport code.";

    private static final Map<String, String> CITY_TO_IATA = Map.ofEntries(
            Map.entry("hyderabad", "HYD"),
            Map.entry("goa", "GOI"),
            Map.entry("mumbai", "BOM"),
            Map.entry("delhi", "DEL"),
            Map.entry("bengaluru", "BLR"),
            Map.entry("chennai", "MAA"),
            Map.entry("kolkata", "CCU"),
            Map.entry("pune", "PNQ"),
            Map.entry("ahmedabad", "AMD"),
            Map.entry("jaipur", "JAI"),
            Map.entry("lucknow", "LKO"),
            Map.entry("kochi", "COK"),
            Map.entry("thiruvananthapuram", "TRV"),
            Map.entry("visakhapatnam", "VTZ"),
            Map.entry("nagpur", "NAG"),
            Map.entry("indore", "IDR"),
            Map.entry("coimbatore", "CJB"),
            Map.entry("surat", "STV"),
            Map.entry("bhubaneswar", "BBI"),
            Map.entry("guwahati", "GAU")
    );

    public String resolve(String location) {
        if (location == null) {
            throw new IllegalArgumentException(UNSUPPORTED_LOCATION_MESSAGE);
        }

        String iataCode = CITY_TO_IATA.get(location.trim().toLowerCase(Locale.ROOT));
        if (iataCode != null) {
            return iataCode;
        }

        String normalized = location.trim().toUpperCase(Locale.ROOT);
        if (normalized.matches("[A-Z]{3}")) {
            return normalized;
        }
        throw new IllegalArgumentException(UNSUPPORTED_LOCATION_MESSAGE);
    }
}
