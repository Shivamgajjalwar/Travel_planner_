package com.travelplanner.integration.railway;

import com.travelplanner.integration.railway.dto.*;
import java.util.List;
import java.util.Map;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class IndianRailwayIntegrationService {
    private final IndianRailwayClient client; private final IndianRailwayResponseMapper mapper;
    public IndianRailwayIntegrationService(IndianRailwayClient client, IndianRailwayResponseMapper mapper) { this.client = client; this.mapper = mapper; }
    @Cacheable("railwayStations") public List<StationSuggestion> stationAutocomplete(String query) { return mapper.stations(client.get("/autocomplete/station/" + query)); }
    @Cacheable("railwayTrains") public List<StationSuggestion> trainAutocomplete(String query) { return mapper.stations(client.get("/autocomplete/train/" + query)); }
    public List<TrainOption> trainsBetween(String from, String to) { return mapper.trains(client.get("/between/" + from + "/" + to), from, to); }
    @Cacheable("railwayTrainDetails") public TrainDetails trainDetails(String trainNo, String from, String to, String travelClass) { return mapper.details(client.get("/train/" + trainNo), client.get("/schedule/" + trainNo), client.get("/fare", Map.of("train", trainNo, "from", from == null ? "" : from, "to", to == null ? "" : to, "class", travelClass == null ? "" : travelClass))); }
    public LiveTrainStatus liveStatus(String trainNo) { return mapper.live(client.get("/live-train/" + trainNo + "/status")); }
    public PnrStatus pnrStatus(String pnr) { return mapper.pnr(client.get("/getPNRStatus/" + pnr)); }
}
