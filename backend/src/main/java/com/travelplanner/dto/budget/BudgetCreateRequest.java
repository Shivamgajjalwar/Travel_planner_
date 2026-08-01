package com.travelplanner.dto.budget;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetCreateRequest {

    @NotNull(message = "tripId is required")
    private Long tripId;

    @NotNull(message = "totalBudget is required")
    @Positive(message = "totalBudget must be greater than 0")
    private BigDecimal totalBudget;
}
