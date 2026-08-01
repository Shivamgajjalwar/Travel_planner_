package com.travelplanner.controller;

import com.travelplanner.dto.places.PlaceResponseDto;
import com.travelplanner.service.interfaces.PlacesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/places")
public class PlacesController {

  private final PlacesService placesService;

  public PlacesController(PlacesService placesService) {
    this.placesService = placesService;
  }

  @GetMapping("/nearby")
  public ResponseEntity<List<PlaceResponseDto>> getNearbyPlaces(
      @RequestParam Double lat,
      @RequestParam Double lon) {

    List<PlaceResponseDto> response = placesService.getNearbyPlaces(lat, lon);

    return ResponseEntity.ok(response);
  }
}