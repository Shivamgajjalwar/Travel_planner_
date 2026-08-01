package com.travelplanner.controller;

import com.travelplanner.dto.destination.CitySearchResponseDto;
import com.travelplanner.service.interfaces.DestinationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/destinations")
public class DestinationController {

  private final DestinationService destinationService;

  public DestinationController(DestinationService destinationService) {
    this.destinationService = destinationService;
  }

  @GetMapping("/search")
  public ResponseEntity<CitySearchResponseDto> searchDestinations(
      @RequestParam String query) {

    CitySearchResponseDto response = destinationService.searchDestinations(query);

    return ResponseEntity.ok(response);
  }
}