package com.travelplanner.integration.flight.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AviationstackFlight {
    private String flight_date;
    private Airline airline;
    private Flight flight;
    private Airport departure;
    private Airport arrival;

    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Airline { private String name; }
    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Flight { private String number; private String iata; }
    @Data @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Airport { private String airport; private String iata; private String scheduled; private String estimated; }
}
