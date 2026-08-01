package com.travelplanner.mapper;

import com.travelplanner.dto.expense.ExpenseRequest;
import com.travelplanner.dto.expense.ExpenseResponse;
import com.travelplanner.entity.Budget;
import com.travelplanner.entity.Expense;

public final class ExpenseMapper {

    private ExpenseMapper() {
    }

    public static Expense toEntity(ExpenseRequest request, Budget budget) {
        return Expense.builder()
                .tripId(request.getTripId())
                .budget(budget)
                .title(request.getTitle())
                .category(request.getCategory())
                .amount(request.getAmount())
                .date(request.getDate())
                .notes(request.getNotes())
                .build();
    }

    /**
     * Only mutates the editable fields. tripId/budget are intentionally left
     * untouched on edit - moving an expense to a different trip is not part
     * of this API and shouldn't happen just because a client resent tripId.
     */
    public static void updateEntity(Expense expense, ExpenseRequest request) {
        expense.setTitle(request.getTitle());
        expense.setCategory(request.getCategory());
        expense.setAmount(request.getAmount());
        expense.setDate(request.getDate());
        expense.setNotes(request.getNotes());
    }

    public static ExpenseResponse toResponse(Expense expense) {
        return ExpenseResponse.builder()
                .id(expense.getId())
                .tripId(expense.getTripId())
                .title(expense.getTitle())
                .category(expense.getCategory())
                .amount(expense.getAmount())
                .date(expense.getDate())
                .notes(expense.getNotes())
                .build();
    }
}
