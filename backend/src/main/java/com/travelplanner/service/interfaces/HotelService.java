package com.travelplanner.service.interfaces;

import com.travelplanner.dto.hotel.HotelResponseDto;

import java.util.List;

public interface HotelService {

  List<HotelResponseDto> getNearbyHotels(Double latitude, Double longitude);

}