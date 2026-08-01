package com.travelplanner.dto.admin;
import java.math.BigDecimal;
public record BudgetSummaryResponse(BigDecimal averageBudget, BigDecimal averageExpense, BigDecimal highestBudget, BigDecimal lowestBudget, BigDecimal averageRemainingBudget) { }
