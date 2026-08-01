package com.travelplanner.external.places.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlaceProperties {

  private String name;

  private String formatted;

  private List<String> categories;

}