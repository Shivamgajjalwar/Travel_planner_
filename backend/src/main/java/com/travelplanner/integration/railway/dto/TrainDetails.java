package com.travelplanner.integration.railway.dto;
import java.util.List;
public record TrainDetails(String trainNo, String name, String journeyTime, String distance, Boolean pantryAvailable, List<String> availableClasses, List<SeatOption> fares) {}
