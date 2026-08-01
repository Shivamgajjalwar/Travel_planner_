package com.travelplanner.integration.railway;

import com.fasterxml.jackson.databind.JsonNode;
import com.travelplanner.integration.railway.dto.*;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class IndianRailwayResponseMapper {
    public List<StationSuggestion> stations(JsonNode root) {
        List<StationSuggestion> result = new ArrayList<>();
        for (JsonNode node : array(root)) {
            JsonNode station = node.has("station") ? node.path("station") : node;
            String code = text(station, "code", "station_code", "stationCode", "s_code", "stationCode1");
            String name = text(station, "name", "station_name", "stationName", "s_name", "stationName1");
            if (!code.isBlank()) result.add(new StationSuggestion(name.isBlank() ? code : name, code));
        }
        return result;
    }
    public List<TrainOption> trains(JsonNode root, String source, String destination) {
        List<TrainOption> result = new ArrayList<>();
        for (JsonNode node : array(root)) {
            String no = text(node, "train_number", "trainNo", "trainNumber", "number", "train_no", "train_num");
            if (no.isBlank()) continue;
            String name = text(node, "train_name", "trainName", "name");
            String departure = text(node, "departure_time", "departure", "dep_time", "from_std", "depTime");
            String arrival = text(node, "arrival_time", "arrival", "arr_time", "to_sta", "arrTime");
            String duration = text(node, "duration", "travel_time", "journey_time");
            String days = text(node, "running_days", "run_days", "runs_on", "runningDays");
            List<SeatOption> classes = strings(node, "classes", "available_classes", "availableClasses", "class")
                    .stream().map(value -> new SeatOption(value, value, 0, "")).toList();
            result.add(new TrainOption(no, no, name, source, destination, departure, arrival, duration, days, text(node, "train_type", "type", "trainType"), List.of(), classes, 0, text(node, "distance", "total_distance"), text(node, "operator", "railway")));
        }
        return result;
    }
    public TrainDetails details(JsonNode train, JsonNode schedule, JsonNode fare) {
        JsonNode data = data(train); JsonNode scheduleData = data(schedule);
        List<String> classes = strings(data, "classes", "available_classes", "class"); if (classes.isEmpty()) classes = strings(fare, "classes", "available_classes", "class");
        List<SeatOption> fares = new ArrayList<>();
        for (JsonNode node : array(fare)) { String clazz = text(node, "class", "class_code", "travel_class"); String value = text(node, "fare", "price", "total_fare"); if (!clazz.isBlank() || !value.isBlank()) fares.add(new SeatOption(clazz, clazz, number(value), text(node, "availability", "available"))); }
        return new TrainDetails(text(data, "train_number", "trainNo", "number"), text(data, "train_name", "name"), first(text(data, "journey_time", "duration", "travel_time"), text(scheduleData, "journey_time", "duration")), text(data, "distance", "total_distance"), bool(data, "pantry", "pantry_available", "has_pantry"), classes, fares);
    }
    public LiveTrainStatus live(JsonNode root) { JsonNode d = data(root); return new LiveTrainStatus(text(d, "current_station", "currentStation", "current_station_name"), text(d, "delay", "late", "delay_minutes"), text(d, "progress", "status"), text(d, "next_station", "nextStation", "next_station_name"), text(d, "platform", "platform_number"), text(d, "last_updated", "updated_at", "updatedAt")); }
    public PnrStatus pnr(JsonNode root) { JsonNode d = data(root); List<PnrStatus.PassengerStatus> people = new ArrayList<>(); for (JsonNode node : array(d.path("passengers"))) people.add(new PnrStatus.PassengerStatus(text(node, "current_status", "status"), text(node, "coach"), text(node, "berth", "berth_number"))); return new PnrStatus(people, text(d, "chart_status", "chartPrepared")); }
    private JsonNode data(JsonNode node) { return node != null && node.has("data") ? node.get("data") : node; }
    private List<JsonNode> array(JsonNode root) { JsonNode d = data(root); if (d != null && d.isArray()) { List<JsonNode> x = new ArrayList<>(); d.forEach(x::add); return x; } for (String key : List.of("stations", "stationList", "trains", "trainList", "results", "fare", "fares", "data")) if (d != null && d.path(key).isArray()) { List<JsonNode> x = new ArrayList<>(); d.path(key).forEach(x::add); return x; } return List.of(); }
    private String text(JsonNode n, String... names) { if (n != null) for (String name : names) if (!n.path(name).isMissingNode() && !n.path(name).isNull()) { JsonNode value = n.path(name); if (value.isArray()) { List<String> values = new ArrayList<>(); value.forEach(item -> values.add(item.asText())); return String.join(", ", values); } return value.asText(""); } return ""; }
    private Boolean bool(JsonNode n, String... names) { String value = text(n, names); return value.isBlank() ? null : Boolean.valueOf(value); }
    private List<String> strings(JsonNode n, String... names) { for (String name : names) if (n != null && n.path(name).isArray()) { List<String> values = new ArrayList<>(); n.path(name).forEach(x -> values.add(x.isObject() ? text(x, "class", "class_code", "code", "name") : x.asText())); return values.stream().filter(value -> !value.isBlank()).toList(); } return List.of(); }
    private String first(String a, String b) { return a.isBlank() ? b : a; }
    private double number(String value) { try { return Double.parseDouble(value.replaceAll("[^0-9.]", "")); } catch (Exception ignored) { return 0; } }
}
