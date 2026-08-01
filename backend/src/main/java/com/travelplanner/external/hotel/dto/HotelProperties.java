package com.travelplanner.external.hotel.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HotelProperties {

  private String name;

  private String formatted;

  private String website;

  private String phone;

}