package com.travelplanner.dto.admin;

import java.util.List;

public record PagedUserResponse(List<AdminUserResponse> content, int page, int size, long totalElements,
                                int totalPages, boolean first, boolean last) {
}
