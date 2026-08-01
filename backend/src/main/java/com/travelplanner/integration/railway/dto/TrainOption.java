package com.travelplanner.integration.railway.dto;
import java.util.List;
public record TrainOption(String id, String trainNo, String name, String source, String destination, String departTime, String arrivalTime, String duration, String runningDays, String type, List<String> amenities, List<SeatOption> seats, double price, String distance, String operator) {}
