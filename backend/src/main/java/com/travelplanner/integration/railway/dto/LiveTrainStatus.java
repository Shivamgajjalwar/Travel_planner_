package com.travelplanner.integration.railway.dto;
public record LiveTrainStatus(String currentStation, String delay, String progress, String nextStation, String platform, String lastUpdated) {}
