package com.travelplanner.dto.recommendation;

import com.travelplanner.entity.CostLevel;
import com.travelplanner.entity.InterestType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationItemResponse {

    private Long id;
    private String name;
    private String description;
    private CostLevel costLevel;
    private Double rating;

    /** 0-100, how well this item matches the request. Higher = better fit. */
    private Double matchScore;

    /** Which of the requester's interests this item actually satisfies - kept
     *  for transparency, since this is a rule-based engine, not a black box. */
    private Set<InterestType> matchedInterests;
}
