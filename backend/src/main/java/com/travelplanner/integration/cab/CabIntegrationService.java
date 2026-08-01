package com.travelplanner.integration.cab;

import com.travelplanner.integration.cab.dto.CabOption;
import com.travelplanner.integration.cab.dto.CabSearchRequest;
import com.travelplanner.integration.cab.dto.CabSearchResponse;
import com.travelplanner.integration.cab.dto.OpenRouteServiceFeature;
import com.travelplanner.integration.cab.dto.OpenRouteServiceResponse;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CabIntegrationService {

  private static final Logger log = LoggerFactory.getLogger(CabIntegrationService.class);

  private final CabClient cabClient;
  private final CabMapper cabMapper;

  public CabIntegrationService(
      CabClient cabClient,
      CabMapper cabMapper) {

    this.cabClient = cabClient;
    this.cabMapper = cabMapper;
  }

  public CabSearchResponse searchCabs(CabSearchRequest request) {

    log.info(
        "Cab search requested: pickup={}, drop={}, passengers={}",
        request.getPickupLocation(),
        request.getDropLocation(),
        request.getPassengers());

    OpenRouteServiceResponse response = cabClient.searchRoute(request);

    List<OpenRouteServiceFeature> routes = response == null || response.getFeatures() == null
        ? Collections.emptyList()
        : response.getFeatures();

    if (routes.isEmpty()) {

      log.info("No routes returned by OpenRouteService.");

      return new CabSearchResponse(
          Collections.emptyList(),
          "No cab routes found.");
    }

    List<CabOption> cabOptions = cabMapper.toCabOptions(
        routes.get(0),
        request.getPickupLocation(),
        request.getDropLocation());

    log.info(
        "Generated {} cab options.",
        cabOptions.size());

    return new CabSearchResponse(
        cabOptions,
        "Cab options fetched successfully.");
  }
}