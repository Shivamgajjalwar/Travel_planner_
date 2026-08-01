package com.travelplanner.mapper;

import com.travelplanner.dto.budget.BudgetResponse;
import com.travelplanner.entity.Budget;
import com.travelplanner.util.BudgetCalculator;

import java.math.BigDecimal;

public final class BudgetMapper {

    private BudgetMapper() {
    }

    public static BudgetResponse toResponse(Budget budget, BigDecimal totalSpent) {

        BigDecimal remaining = BudgetCalculator.calculateRemainingBudget(budget.getTotalBudget(), totalSpent);
        double percentageUsed = BudgetCalculator.calculatePercentageUsed(budget.getTotalBudget(), totalSpent);

        return BudgetResponse.builder()
                .id(budget.getId())
                .tripId(budget.getTripId())
                .totalBudget(budget.getTotalBudget())
                .totalSpent(totalSpent)
                .remainingBudget(remaining)
                .percentageUsed(percentageUsed)
                .build();
    }
}
