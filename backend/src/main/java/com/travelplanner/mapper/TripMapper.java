package com.travelplanner.mapper;

import com.travelplanner.dto.trip.TripResponse;
import com.travelplanner.entity.Trip;
import org.springframework.stereotype.Component;

@Component
public class TripMapper {

    public TripResponse toTripResponse(Trip trip) {
        return new TripResponse(
                trip.getId(),
                trip.getTripName(),
                trip.getDestinationName(),
                trip.getDestinationPlaceId(),
                trip.getDestinationImageUrl(),
                trip.getDestinationLatitude(),
                trip.getDestinationLongitude(),
                trip.getDescription(),
                trip.getSelectedHotelName(),
                trip.getHotelAddress(),
                trip.getTravellers(),
                trip.getStartDate(),
                trip.getEndDate(),
                trip.getBudget(),
                trip.getTripType(),
                trip.getStatus(),
                trip.getCreatedAt(),
                trip.getUpdatedAt(),
                trip.getCreatedBy().getId(),
                trip.getCreatedBy().getEmail(),
                trip.getPlannedTransportTypes(),
                trip.getHotelCost()
        );
    }
}
