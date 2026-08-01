package com.travelplanner.service.impl;

import com.travelplanner.dto.expense.ExpenseRequest;
import com.travelplanner.dto.expense.ExpenseResponse;
import com.travelplanner.entity.Budget;
import com.travelplanner.entity.Expense;
import com.travelplanner.exception.ResourceNotFoundException;
import com.travelplanner.mapper.ExpenseMapper;
import com.travelplanner.repository.BudgetRepository;
import com.travelplanner.repository.ExpenseRepository;
import com.travelplanner.repository.TripRepository;
import com.travelplanner.service.interfaces.ExpenseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final TripRepository tripRepository;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository,
                               BudgetRepository budgetRepository,
                               TripRepository tripRepository) {
        this.expenseRepository = expenseRepository;
        this.budgetRepository = budgetRepository;
        this.tripRepository = tripRepository;
    }

    @Override
    @Transactional
    public ExpenseResponse addExpense(String email, ExpenseRequest request) {

        requireOwnedTrip(email, request.getTripId());

        // A budget must exist for the trip first - this is what lets
        // totalSpent/remainingBudget/percentageUsed stay automatically
        // correct: every expense is always attached to exactly one budget.
        Budget budget = budgetRepository.findByTripId(request.getTripId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No budget found for tripId " + request.getTripId()
                                + ". Create a budget for this trip before adding expenses."));

        Expense expense = ExpenseMapper.toEntity(request, budget);
        Expense saved = expenseRepository.save(expense);

        return ExpenseMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByTripId(String email, Long tripId) {

        requireOwnedTrip(email, tripId);

        return expenseRepository.findByTripIdOrderByDateDesc(tripId)
                .stream()
                .map(ExpenseMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ExpenseResponse updateExpense(String email, Long id, ExpenseRequest request) {

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No expense found with id " + id));
        requireOwnedTrip(email, expense.getTripId());

        ExpenseMapper.updateEntity(expense, request);
        Expense saved = expenseRepository.save(expense);

        return ExpenseMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteExpense(String email, Long id) {

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No expense found with id " + id));
        requireOwnedTrip(email, expense.getTripId());

        expenseRepository.delete(expense);
    }

    private void requireOwnedTrip(String email, Long tripId) {
        boolean ownsTrip = tripRepository.findById(tripId)
                .map(trip -> trip.getCreatedBy().getEmail().equalsIgnoreCase(email))
                .orElse(false);
        if (!ownsTrip) {
            throw new ResourceNotFoundException("Trip not found.");
        }
    }
}
