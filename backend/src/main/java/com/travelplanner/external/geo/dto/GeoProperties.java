package com.travelplanner.external.geo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeoProperties {

  private String city;

  private String name;

  private String state;

  private String country;

  private String formatted;

  private GeoTimezone timezone;

  @JsonProperty("place_id")
  private String placeId;

  @JsonProperty("lat")
  private Double latitude;

  @JsonProperty("lon")
  private Double longitude;
}
