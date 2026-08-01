package com.travelplanner.integration.cab;

import com.travelplanner.integration.cab.dto.CabOption;
import com.travelplanner.integration.cab.dto.OpenRouteServiceFeature;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CabMapper {

  public List<CabOption> toCabOptions(OpenRouteServiceFeature feature,
      String pickupLocation,
      String dropLocation) {

    if (feature == null
        || feature.getProperties() == null
        || feature.getProperties().getSummary() == null) {

      return List.of();
    }

    double distanceMeters = feature.getProperties().getSummary().getDistance();
    double durationSeconds = feature.getProperties().getSummary().getDuration();

    double distanceKm = Math.round((distanceMeters / 1000.0) * 100.0) / 100.0;

    String duration = formatDuration(durationSeconds);

    List<CabOption> cabs = new ArrayList<>();

    cabs.add(buildCab(
        "Mini",
        "Maruti Swift",
        "Rahul Sharma",
        "MH12AB1234",
        4.8,
        pickupLocation,
        dropLocation,
        distanceKm,
        duration,
        calculateFare(distanceKm, 50, 12)));

    cabs.add(buildCab(
        "Sedan",
        "Maruti Dzire",
        "Amit Patil",
        "MH14CD5678",
        4.9,
        pickupLocation,
        dropLocation,
        distanceKm,
        duration,
        calculateFare(distanceKm, 80, 16)));

    cabs.add(buildCab(
        "SUV",
        "Toyota Innova",
        "Vikram Singh",
        "MH43EF9012",
        4.7,
        pickupLocation,
        dropLocation,
        distanceKm,
        duration,
        calculateFare(distanceKm, 120, 22)));

    return cabs;
  }

  private CabOption buildCab(
      String cabType,
      String vehicleModel,
      String driverName,
      String vehicleNumber,
      Double rating,
      String pickup,
      String drop,
      Double distance,
      String duration,
      Double fare) {

    return CabOption.builder()
        .cabType(cabType)
        .vehicleModel(vehicleModel)
        .vehicleNumber(vehicleNumber)
        .driverName(driverName)
        .driverRating(rating)
        .pickupLocation(pickup)
        .dropLocation(drop)
        .distance(distance)
        .estimatedDuration(duration)
        .estimatedFare(fare)
        .currency("INR")
        .transportType("CAB")
        .availability("AVAILABLE")
        .build();
  }

  private Double calculateFare(double distanceKm,
      double baseFare,
      double perKmRate) {

    return Math.round((baseFare + (distanceKm * perKmRate)) * 100.0) / 100.0;
  }

  private String formatDuration(double seconds) {

    long minutes = Math.round(seconds / 60);

    long hours = minutes / 60;
    long remainingMinutes = minutes % 60;

    if (hours > 0) {
      return hours + " hr " + remainingMinutes + " min";
    }

    return remainingMinutes + " min";
  }
}