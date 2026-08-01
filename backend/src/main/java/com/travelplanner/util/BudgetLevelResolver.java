package com.travelplanner.util;

import com.travelplanner.entity.CostLevel;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Turns a total trip budget + trip length into one of LOW/MEDIUM/HIGH so the
 * scorer can compare it against each catalog item's costLevel. Thresholds
 * are per-day spend and are configurable (see RecommendationProperties /
 * application.properties) rather than hardcoded, since "low" and "high"
 * budgets vary a lot by currency and destination.
 */
public final class BudgetLevelResolver {

    private BudgetLevelResolver() {
    }

    public static CostLevel resolve(BigDecimal totalBudget,
                                     int durationDays,
                                     double lowThresholdPerDay,
                                     double highThresholdPerDay) {

        int safeDuration = Math.max(durationDays, 1);

        BigDecimal perDay = totalBudget.divide(BigDecimal.valueOf(safeDuration), 2, RoundingMode.HALF_UP);
        double perDayValue = perDay.doubleValue();

        if (perDayValue < lowThresholdPerDay) {
            return CostLevel.LOW;
        }
        if (perDayValue <= highThresholdPerDay) {
            return CostLevel.MEDIUM;
        }
        return CostLevel.HIGH;
    }
}
