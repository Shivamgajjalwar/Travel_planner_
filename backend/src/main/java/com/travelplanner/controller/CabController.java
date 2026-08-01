package com.travelplanner.controller;

import com.travelplanner.dto.common.ApiResponse;
import com.travelplanner.integration.cab.CabIntegrationService;
import com.travelplanner.integration.cab.dto.CabOption;
import com.travelplanner.integration.cab.dto.CabSearchRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cabs")
public class CabController {

  private final CabIntegrationService cabIntegrationService;

  public CabController(CabIntegrationService cabIntegrationService) {
    this.cabIntegrationService = cabIntegrationService;
  }

  @PostMapping("/search")
  public ResponseEntity<ApiResponse<List<CabOption>>> search(
      @Valid @RequestBody CabSearchRequest request) {

    var searchResponse = cabIntegrationService.searchCabs(request);

    List<CabOption> cabs = searchResponse.getCabs();

    String message = cabs.isEmpty()
        ? "No cabs found"
        : "Cab options found";

    return ResponseEntity.ok(
        ApiResponse.success(
            message,
            searchResponse.getMessage(),
            cabs));
  }
}