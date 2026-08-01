package com.travelplanner.integration.flight;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AirportCodeResolverTest {
    private final AirportCodeResolver resolver = new AirportCodeResolver();

    @Test
    void resolvesSupportedCitiesAndIataCodesWithoutExternalLookup() {
        assertEquals("HYD", resolver.resolve(" Hyderabad "));
        assertEquals("GOI", resolver.resolve("goa"));
        assertEquals("HYD", resolver.resolve("hyd"));
        assertEquals("GOI", resolver.resolve("GOI"));
    }

    @Test
    void rejectsUnsupportedLocationsLocally() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> resolver.resolve("UnknownCity"));

        assertEquals("Unsupported origin or destination. Please enter a supported city or a valid IATA airport code.",
                exception.getMessage());
    }
}
