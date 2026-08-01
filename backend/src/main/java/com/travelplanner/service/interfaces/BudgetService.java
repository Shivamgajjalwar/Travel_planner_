package com.travelplanner.service.interfaces;

import com.travelplanner.dto.budget.BudgetCreateRequest;
import com.travelplanner.dto.budget.BudgetResponse;
import com.travelplanner.dto.budget.BudgetUpdateRequest;

public interface BudgetService {

    BudgetResponse createBudget(String email, BudgetCreateRequest request);

    BudgetResponse getBudgetByTripId(String email, Long tripId);

    BudgetResponse updateBudget(String email, Long id, BudgetUpdateRequest request);

    void deleteBudget(String email, Long id);
}
