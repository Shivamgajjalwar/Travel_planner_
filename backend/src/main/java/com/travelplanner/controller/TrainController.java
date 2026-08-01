package com.travelplanner.controller;

import com.travelplanner.dto.common.ApiResponse;
import com.travelplanner.integration.railway.IndianRailwayIntegrationService;
import com.travelplanner.integration.railway.dto.*;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trains")
public class TrainController {
    private final IndianRailwayIntegrationService railway;
    public TrainController(IndianRailwayIntegrationService railway) { this.railway = railway; }
    @GetMapping("/stations/autocomplete") public ResponseEntity<ApiResponse<List<StationSuggestion>>> stations(@RequestParam String query) { return ResponseEntity.ok(ApiResponse.success("Station suggestions", railway.stationAutocomplete(query))); }
    @GetMapping("/autocomplete") public ResponseEntity<ApiResponse<List<StationSuggestion>>> trains(@RequestParam String query) { return ResponseEntity.ok(ApiResponse.success("Train suggestions", railway.trainAutocomplete(query))); }
    @GetMapping("/between") public ResponseEntity<ApiResponse<List<TrainOption>>> between(@RequestParam String from, @RequestParam String to) { return ResponseEntity.ok(ApiResponse.success("Trains found", railway.trainsBetween(from, to))); }
    @GetMapping("/{trainNo}/details") public ResponseEntity<ApiResponse<TrainDetails>> details(@PathVariable String trainNo, @RequestParam(required = false) String from, @RequestParam(required = false) String to, @RequestParam(required = false, name = "class") String travelClass) { return ResponseEntity.ok(ApiResponse.success("Train details", railway.trainDetails(trainNo, from, to, travelClass))); }
    @GetMapping("/{trainNo}/live-status") public ResponseEntity<ApiResponse<LiveTrainStatus>> live(@PathVariable String trainNo) { return ResponseEntity.ok(ApiResponse.success("Live train status", railway.liveStatus(trainNo))); }
    @GetMapping("/pnr/{pnr}") public ResponseEntity<ApiResponse<PnrStatus>> pnr(@PathVariable String pnr) { return ResponseEntity.ok(ApiResponse.success("PNR status", railway.pnrStatus(pnr))); }
}
