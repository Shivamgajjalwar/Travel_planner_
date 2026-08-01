package com.travelplanner.integration.flight.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AviationstackResponse {
    private List<AviationstackFlight> data;
}
