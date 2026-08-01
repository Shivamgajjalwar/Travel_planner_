package com.travelplanner.dto.admin;

import com.travelplanner.entity.TripStatus;
import jakarta.validation.constraints.NotNull;
public record AdminTripStatusRequest(@NotNull TripStatus status) { }
