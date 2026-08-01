package com.travelplanner.dto.destination;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CitySuggestionDto {

  private String city;

  private String state;

  private String country;

  private String formattedAddress;

  private String timezone;

  private Double latitude;

  private Double longitude;

  private String placeId;
}
