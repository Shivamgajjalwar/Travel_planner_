package com.travelplanner.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Centralizes the two derived-figure formulas so BudgetServiceImpl and
 * BudgetMapper can't ever compute them slightly differently by accident.
 *
 *   remainingBudget = totalBudget - totalSpent
 *   percentageUsed  = (totalSpent / totalBudget) * 100
 */
public final class BudgetCalculator {

    private BudgetCalculator() {
    }

    public static BigDecimal calculateRemainingBudget(BigDecimal totalBudget, BigDecimal totalSpent) {
        return totalBudget.subtract(totalSpent).setScale(2, RoundingMode.HALF_UP);
    }

    public static double calculatePercentageUsed(BigDecimal totalBudget, BigDecimal totalSpent) {

        if (totalBudget == null || totalBudget.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }

        BigDecimal percentage = totalSpent
                .multiply(BigDecimal.valueOf(100))
                .divide(totalBudget, 2, RoundingMode.HALF_UP);

        return percentage.doubleValue();
    }
}
