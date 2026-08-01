package com.travelplanner.integration.railway.dto;
import java.util.List;
public record PnrStatus(List<PassengerStatus> passengers, String chartStatus) { public record PassengerStatus(String status, String coach, String berth) {} }
