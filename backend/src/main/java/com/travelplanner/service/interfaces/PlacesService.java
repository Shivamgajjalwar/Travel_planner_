package com.travelplanner.service.interfaces;

import com.travelplanner.dto.places.PlaceResponseDto;

import java.util.List;

public interface PlacesService {

  List<PlaceResponseDto> getNearbyPlaces(Double latitude, Double longitude);

}