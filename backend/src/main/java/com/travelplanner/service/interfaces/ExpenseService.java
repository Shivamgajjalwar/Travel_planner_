package com.travelplanner.service.interfaces;

import com.travelplanner.dto.expense.ExpenseRequest;
import com.travelplanner.dto.expense.ExpenseResponse;

import java.util.List;

public interface ExpenseService {

    ExpenseResponse addExpense(String email, ExpenseRequest request);

    List<ExpenseResponse> getExpensesByTripId(String email, Long tripId);

    ExpenseResponse updateExpense(String email, Long id, ExpenseRequest request);

    void deleteExpense(String email, Long id);
}
