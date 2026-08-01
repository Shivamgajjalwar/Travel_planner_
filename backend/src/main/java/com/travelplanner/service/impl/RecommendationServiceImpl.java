package com.travelplanner.service.impl;

import com.travelplanner.config.RecommendationProperties;
import com.travelplanner.dto.recommendation.RecommendationItemResponse;
import com.travelplanner.dto.recommendation.RecommendationRequest;
import com.travelplanner.dto.recommendation.RecommendationResponse;
import com.travelplanner.entity.CostLevel;
import com.travelplanner.entity.RecommendationCategory;
import com.travelplanner.entity.RecommendationItem;
import com.travelplanner.mapper.RecommendationMapper;
import com.travelplanner.repository.RecommendationItemRepository;
import com.travelplanner.service.interfaces.RecommendationService;
import com.travelplanner.util.BudgetLevelResolver;
import com.travelplanner.util.RecommendationScorer;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    private final RecommendationItemRepository recommendationItemRepository;
    private final RecommendationProperties properties;

    public RecommendationServiceImpl(RecommendationItemRepository recommendationItemRepository,
                                      RecommendationProperties properties) {
        this.recommendationItemRepository = recommendationItemRepository;
        this.properties = properties;
    }

    @Override
    public RecommendationResponse getRecommendations(RecommendationRequest request) {

        CostLevel budgetLevel = BudgetLevelResolver.resolve(
                request.getBudget(),
                request.getDuration(),
                properties.getLowBudgetThresholdPerDay(),
                properties.getHighBudgetThresholdPerDay());

        return RecommendationResponse.builder()
                .destination(request.getDestination())
                .budgetLevel(budgetLevel)
                .activities(rankCategory(RecommendationCategory.ACTIVITY, request, budgetLevel))
                .restaurants(rankCategory(RecommendationCategory.RESTAURANT, request, budgetLevel))
                .touristPlaces(rankCategory(RecommendationCategory.TOURIST_PLACE, request, budgetLevel))
                .hotels(rankCategory(RecommendationCategory.HOTEL, request, budgetLevel))
                .build();
    }

    private List<RecommendationItemResponse> rankCategory(RecommendationCategory category,
                                                            RecommendationRequest request,
                                                            CostLevel budgetLevel) {

        List<RecommendationItem> candidates =
                recommendationItemRepository.findCandidates(category, request.getDestination());

        return candidates.stream()
                .map(item -> RecommendationMapper.toResponse(
                        item,
                        RecommendationScorer.scoreAsPercentage(item, request, budgetLevel),
                        RecommendationScorer.matchedInterests(item, request)))
                .sorted(Comparator.comparingDouble(RecommendationItemResponse::getMatchScore).reversed())
                .limit(properties.getMaxResultsPerCategory())
                .toList();
    }
}
