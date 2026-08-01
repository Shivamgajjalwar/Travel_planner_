package com.travelplanner.external.geo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeoFeature {

  private String type;
  private GeoProperties properties;
  private GeoGeometry geometry;

}
