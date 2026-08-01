package com.travelplanner.service.impl;

import com.travelplanner.dto.destination.CitySearchResponseDto;
import com.travelplanner.external.geo.GeoApiClient;
import com.travelplanner.service.interfaces.DestinationService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DestinationServiceImpl implements DestinationService {

  private final GeoApiClient geoApiClient;

  public DestinationServiceImpl(GeoApiClient geoApiClient) {
    this.geoApiClient = geoApiClient;
  }

  @Override
  public CitySearchResponseDto searchDestinations(String query) {

    if (!StringUtils.hasText(query)) {
      throw new IllegalArgumentException("Search query cannot be empty.");
    }

    return geoApiClient.searchCities(query.trim());
  }
}