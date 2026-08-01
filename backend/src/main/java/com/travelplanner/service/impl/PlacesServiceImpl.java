package com.travelplanner.service.impl;

import com.travelplanner.dto.places.PlaceResponseDto;
import com.travelplanner.external.places.PlacesApiClient;
import com.travelplanner.external.places.dto.PlaceFeature;
import com.travelplanner.external.places.dto.PlaceProperties;
import com.travelplanner.external.places.dto.PlacesApiResponse;
import com.travelplanner.service.interfaces.PlacesService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PlacesServiceImpl implements PlacesService {

  private final PlacesApiClient placesApiClient;

  public PlacesServiceImpl(PlacesApiClient placesApiClient) {
    this.placesApiClient = placesApiClient;
  }

  @Override
  public List<PlaceResponseDto> getNearbyPlaces(Double latitude, Double longitude) {

    PlacesApiResponse response = placesApiClient.getNearbyPlaces(latitude, longitude);

    List<PlaceResponseDto> places = new ArrayList<>();

    if (response != null && response.getFeatures() != null) {

      for (PlaceFeature feature : response.getFeatures()) {

        PlaceProperties properties = feature.getProperties();

        String category = "Unknown";

        if (properties.getCategories() != null &&
            !properties.getCategories().isEmpty()) {

          category = properties.getCategories().get(0);
        }

        PlaceResponseDto dto = PlaceResponseDto.builder()
            .name(properties.getName())
            .category(category)
            .address(properties.getFormatted())
            .build();

        places.add(dto);
      }
    }

    return places;
  }
}