package com.travelplanner.service.impl;

import com.travelplanner.dto.budget.BudgetCreateRequest;
import com.travelplanner.dto.budget.BudgetResponse;
import com.travelplanner.dto.budget.BudgetUpdateRequest;
import com.travelplanner.entity.Budget;
import com.travelplanner.exception.DuplicateResourceException;
import com.travelplanner.exception.ResourceNotFoundException;
import com.travelplanner.mapper.BudgetMapper;
import com.travelplanner.repository.BudgetRepository;
import com.travelplanner.repository.ExpenseRepository;
import com.travelplanner.repository.TripRepository;
import com.travelplanner.service.interfaces.BudgetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final TripRepository tripRepository;

    public BudgetServiceImpl(BudgetRepository budgetRepository,
                              ExpenseRepository expenseRepository,
                              TripRepository tripRepository) {
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
        this.tripRepository = tripRepository;
    }

    @Override
    @Transactional
    public BudgetResponse createBudget(String email, BudgetCreateRequest request) {

        requireOwnedTrip(email, request.getTripId());

        if (budgetRepository.existsByTripId(request.getTripId())) {
            throw new DuplicateResourceException(
                    "A budget already exists for tripId " + request.getTripId());
        }

        Budget budget = Budget.builder()
                .tripId(request.getTripId())
                .totalBudget(request.getTotalBudget())
                .build();

        Budget saved = budgetRepository.save(budget);

        // Brand-new budget, so totalSpent is always 0 - no need to hit the expense table.
        return BudgetMapper.toResponse(saved, BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetResponse getBudgetByTripId(String email, Long tripId) {

        requireOwnedTrip(email, tripId);

        Budget budget = budgetRepository.findByTripId(tripId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No budget found for tripId " + tripId));

        BigDecimal totalSpent = expenseRepository.sumAmountByBudgetId(budget.getId());

        return BudgetMapper.toResponse(budget, totalSpent);
    }

    @Override
    @Transactional
    public BudgetResponse updateBudget(String email, Long id, BudgetUpdateRequest request) {

        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No budget found with id " + id));
        requireOwnedTrip(email, budget.getTripId());

        budget.setTotalBudget(request.getTotalBudget());

        Budget saved = budgetRepository.save(budget);
        BigDecimal totalSpent = expenseRepository.sumAmountByBudgetId(saved.getId());

        return BudgetMapper.toResponse(saved, totalSpent);
    }

    @Override
    @Transactional
    public void deleteBudget(String email, Long id) {

        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No budget found with id " + id));
        requireOwnedTrip(email, budget.getTripId());

        // cascade = ALL + orphanRemoval on Budget.expenses takes care of the child rows.
        budgetRepository.delete(budget);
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
