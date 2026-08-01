package com.travelplanner.integration.cab.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenRouteServiceResponse {

  private List<OpenRouteServiceFeature> features;
}