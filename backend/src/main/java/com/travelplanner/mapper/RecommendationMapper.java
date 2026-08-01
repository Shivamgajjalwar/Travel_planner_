package com.travelplanner.mapper;

import com.travelplanner.dto.recommendation.RecommendationItemResponse;
import com.travelplanner.entity.InterestType;
import com.travelplanner.entity.RecommendationItem;

import java.util.Set;

public final class RecommendationMapper {

    private RecommendationMapper() {
    }

    public static RecommendationItemResponse toResponse(RecommendationItem item,
                                                          double matchScore,
                                                          Set<InterestType> matchedInterests) {
        return RecommendationItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .costLevel(item.getCostLevel())
                .rating(item.getRating())
                .matchScore(Math.round(matchScore * 10.0) / 10.0)
                .matchedInterests(matchedInterests)
                .build();
    }
}
