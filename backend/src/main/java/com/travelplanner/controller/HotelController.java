package com.travelplanner.controller;

import com.travelplanner.dto.hotel.HotelResponseDto;
import com.travelplanner.service.interfaces.HotelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

  private final HotelService hotelService;

  public HotelController(HotelService hotelService) {
    this.hotelService = hotelService;
  }

  @GetMapping("/nearby")
  public ResponseEntity<List<HotelResponseDto>> getNearbyHotels(
      @RequestParam Double lat,
      @RequestParam Double lon) {

    List<HotelResponseDto> response = hotelService.getNearbyHotels(lat, lon);

    return ResponseEntity.ok(response);
  }
}