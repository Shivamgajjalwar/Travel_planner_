package com.travelplanner.dto.recommendation;

import com.travelplanner.entity.CostLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResponse {

    private String destination;

    /** The budget tier the engine classified this request into (LOW/MEDIUM/HIGH). */
    private CostLevel budgetLevel;

    private List<RecommendationItemResponse> activities;
    private List<RecommendationItemResponse> restaurants;
    private List<RecommendationItemResponse> touristPlaces;
    private List<RecommendationItemResponse> hotels;
}
