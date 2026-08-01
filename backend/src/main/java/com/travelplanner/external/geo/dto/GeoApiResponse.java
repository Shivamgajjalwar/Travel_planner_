package com.travelplanner.external.geo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeoApiResponse {

  private String type;
  private List<GeoFeature> features;

}
