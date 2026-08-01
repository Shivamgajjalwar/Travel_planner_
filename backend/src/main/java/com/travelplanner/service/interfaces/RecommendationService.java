package com.travelplanner.service.interfaces;

import com.travelplanner.dto.recommendation.RecommendationRequest;
import com.travelplanner.dto.recommendation.RecommendationResponse;

public interface RecommendationService {

    RecommendationResponse getRecommendations(RecommendationRequest request);
}
