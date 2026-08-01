package com.travelplanner.dto.recommendation;

import com.travelplanner.entity.InterestType;
import com.travelplanner.entity.TravelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationRequest {

    @NotBlank(message = "destination is required")
    private String destination;

    @NotNull(message = "budget is required")
    @Positive(message = "budget must be greater than 0")
    private BigDecimal budget;

    @NotEmpty(message = "at least one interest is required")
    private List<InterestType> interests;

    @NotNull(message = "travelType is required")
    private TravelType travelType;

    @NotNull(message = "duration is required")
    @Positive(message = "duration must be at least 1 day")
    private Integer duration;
}
