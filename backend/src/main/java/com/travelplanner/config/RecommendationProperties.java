package com.travelplanner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Bound from application.properties (prefix "recommendation"). Keeping these
 * as configuration rather than constants means the budget thresholds can be
 * tuned per currency/market without touching code.
 */
@Component
@ConfigurationProperties(prefix = "recommendation")
public class RecommendationProperties {

    private double lowBudgetThresholdPerDay = 2000.0;
    private double highBudgetThresholdPerDay = 6000.0;
    private int maxResultsPerCategory = 5;

    public double getLowBudgetThresholdPerDay() {
        return lowBudgetThresholdPerDay;
    }

    public void setLowBudgetThresholdPerDay(double lowBudgetThresholdPerDay) {
        this.lowBudgetThresholdPerDay = lowBudgetThresholdPerDay;
    }

    public double getHighBudgetThresholdPerDay() {
        return highBudgetThresholdPerDay;
    }

    public void setHighBudgetThresholdPerDay(double highBudgetThresholdPerDay) {
        this.highBudgetThresholdPerDay = highBudgetThresholdPerDay;
    }

    public int getMaxResultsPerCategory() {
        return maxResultsPerCategory;
    }

    public void setMaxResultsPerCategory(int maxResultsPerCategory) {
        this.maxResultsPerCategory = maxResultsPerCategory;
    }
}
