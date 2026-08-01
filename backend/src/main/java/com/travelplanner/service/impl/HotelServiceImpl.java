package com.travelplanner.service.impl;

import com.travelplanner.dto.hotel.HotelResponseDto;
import com.travelplanner.external.hotel.HotelApiClient;
import com.travelplanner.external.hotel.dto.HotelApiResponse;
import com.travelplanner.external.hotel.dto.HotelFeature;
import com.travelplanner.external.hotel.dto.HotelProperties;
import com.travelplanner.service.interfaces.HotelService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class HotelServiceImpl implements HotelService {

  private final HotelApiClient hotelApiClient;

  public HotelServiceImpl(HotelApiClient hotelApiClient) {
    this.hotelApiClient = hotelApiClient;
  }

  @Override
  public List<HotelResponseDto> getNearbyHotels(Double latitude, Double longitude) {

    HotelApiResponse response = hotelApiClient.getNearbyHotels(latitude, longitude);

    List<HotelResponseDto> hotels = new ArrayList<>();

    if (response != null && response.getFeatures() != null) {

      for (HotelFeature feature : response.getFeatures()) {

        HotelProperties properties = feature.getProperties();

        HotelResponseDto dto = HotelResponseDto.builder()
            .hotelName(properties.getName())
            .address(properties.getFormatted())
            .website(properties.getWebsite())
            .phone(properties.getPhone())
            .build();

        hotels.add(dto);
      }
    }

    return hotels;
  }
}
