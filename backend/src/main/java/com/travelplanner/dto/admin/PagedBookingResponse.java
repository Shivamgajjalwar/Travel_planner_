package com.travelplanner.dto.admin;
import java.util.List;
public record PagedBookingResponse(List<AdminBookingResponse> content, int page, int size, long totalElements, int totalPages, boolean first, boolean last) { }
