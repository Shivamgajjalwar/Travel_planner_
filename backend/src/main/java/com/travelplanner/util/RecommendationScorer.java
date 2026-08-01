package com.travelplanner.util;

import com.travelplanner.dto.recommendation.RecommendationRequest;
import com.travelplanner.entity.CostLevel;
import com.travelplanner.entity.InterestType;
import com.travelplanner.entity.RecommendationItem;

import java.util.HashSet;
import java.util.Set;

/**
 * Deterministic, explainable scoring - no ML/AI involved, just weighted
 * rules over: destination match, interest overlap, budget fit, travel-type
 * suitability, trip-duration fit and a base quality rating. Every item's
 * final score can be traced back to these six factors.
 */
public final class RecommendationScorer {

    private static final double DESTINATION_MATCH_SCORE = 40.0;
    private static final double INTEREST_MATCH_WEIGHT = 15.0;
    private static final double BUDGET_EXACT_MATCH_SCORE = 20.0;
    private static final double BUDGET_ADJACENT_MATCH_SCORE = 8.0;
    private static final double TRAVEL_TYPE_MATCH_SCORE = 15.0;
    private static final double DURATION_FIT_SCORE = 10.0;
    private static final double DURATION_PARTIAL_SCORE = 3.0;
    private static final double RATING_WEIGHT = 2.0;

    /** Assumes at most 3 requested interests meaningfully stack for a single
     *  item - used only to normalize raw scores into a 0-100 display value. */
    private static final double MAX_POSSIBLE_SCORE =
            DESTINATION_MATCH_SCORE
                    + (INTEREST_MATCH_WEIGHT * 3)
                    + BUDGET_EXACT_MATCH_SCORE
                    + TRAVEL_TYPE_MATCH_SCORE
                    + DURATION_FIT_SCORE
                    + (RATING_WEIGHT * 5);

    private RecommendationScorer() {
    }

    public static Set<InterestType> matchedInterests(RecommendationItem item, RecommendationRequest request) {
        Set<InterestType> matched = new HashSet<>(item.getInterestTags());
        matched.retainAll(request.getInterests());
        return matched;
    }

    public static double score(RecommendationItem item, RecommendationRequest request, CostLevel requestedBudgetLevel) {

        double score = 0.0;

        // 1. Destination relevance - a destination-specific item outranks a generic fallback.
        if (item.getDestination() != null && item.getDestination().equalsIgnoreCase(request.getDestination())) {
            score += DESTINATION_MATCH_SCORE;
        }

        // 2. Interest overlap - one point per requested interest this item actually satisfies.
        score += matchedInterests(item, request).size() * INTEREST_MATCH_WEIGHT;

        // 3. Budget fit - exact cost-level match scores highest, one tier off gets partial credit.
        score += budgetFitScore(item.getCostLevel(), requestedBudgetLevel);

        // 4. Travel-type suitability - items with no restriction suit everyone.
        if (item.getSuitableTravelTypes().isEmpty() || item.getSuitableTravelTypes().contains(request.getTravelType())) {
            score += TRAVEL_TYPE_MATCH_SCORE;
        }

        // 5. Duration fit - prefer items that suit how long the trip actually is.
        if (request.getDuration() >= item.getMinDurationDays()) {
            score += DURATION_FIT_SCORE;
        } else {
            score += DURATION_PARTIAL_SCORE;
        }

        // 6. Base quality signal.
        score += item.getRating() * RATING_WEIGHT;

        return score;
    }

    public static double scoreAsPercentage(RecommendationItem item, RecommendationRequest request, CostLevel requestedBudgetLevel) {
        double raw = score(item, request, requestedBudgetLevel);
        return Math.min(100.0, (raw / MAX_POSSIBLE_SCORE) * 100.0);
    }

    private static double budgetFitScore(CostLevel itemLevel, CostLevel requestedLevel) {

        if (itemLevel == requestedLevel) {
            return BUDGET_EXACT_MATCH_SCORE;
        }

        boolean adjacent =
                (itemLevel == CostLevel.LOW && requestedLevel == CostLevel.MEDIUM)
                        || (itemLevel == CostLevel.MEDIUM && requestedLevel == CostLevel.LOW)
                        || (itemLevel == CostLevel.MEDIUM && requestedLevel == CostLevel.HIGH)
                        || (itemLevel == CostLevel.HIGH && requestedLevel == CostLevel.MEDIUM);

        return adjacent ? BUDGET_ADJACENT_MATCH_SCORE : 0.0;
    }
}
