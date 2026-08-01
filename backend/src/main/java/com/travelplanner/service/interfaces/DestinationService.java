package com.travelplanner.service.interfaces;

import com.travelplanner.dto.destination.CitySearchResponseDto;

public interface DestinationService {

  CitySearchResponseDto searchDestinations(String query);

}