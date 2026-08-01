package com.travelplanner.dto.admin;
import java.util.List;
public record PagedTripResponse(List<AdminTripResponse> content, int page, int size, long totalElements, int totalPages, boolean first, boolean last) { }
