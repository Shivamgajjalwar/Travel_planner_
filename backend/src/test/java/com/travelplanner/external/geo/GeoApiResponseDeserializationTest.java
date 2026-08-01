package com.travelplanner.external.geo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.external.geo.dto.GeoApiResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeoApiResponseDeserializationTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void deserializesGeoapifyTimezoneObjectAndGoaName() throws Exception {
        String responseBody = """
                {"type":"FeatureCollection","features":[{"type":"Feature","properties":{
                "country":"India","state":"Goa","name":"Goa","formatted":"Goa, India",
                "lat":15.3004543,"lon":74.0855134,"place_id":"goa-place",
                "timezone":{"name":"Asia/Kolkata","offset_STD":"+05:30"}},
                "geometry":{"type":"Point","coordinates":[74.0855134,15.3004543]}}]}
                """;

        GeoApiResponse response = objectMapper.readValue(responseBody, GeoApiResponse.class);
        var properties = response.getFeatures().get(0).getProperties();

        assertEquals("Goa", properties.getName());
        assertEquals("Asia/Kolkata", properties.getTimezone().getName());
        assertEquals(15.3004543, properties.getLatitude());
        assertEquals(74.0855134, properties.getLongitude());
    }
}
