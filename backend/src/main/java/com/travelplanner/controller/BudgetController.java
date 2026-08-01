package com.travelplanner.controller;

import com.travelplanner.dto.budget.BudgetCreateRequest;
import com.travelplanner.dto.budget.BudgetResponse;
import com.travelplanner.dto.budget.BudgetUpdateRequest;
import com.travelplanner.service.interfaces.BudgetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping
    public ResponseEntity<BudgetResponse> createBudget(Authentication authentication, @Valid @RequestBody BudgetCreateRequest request) {

        BudgetResponse response = budgetService.createBudget(authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<BudgetResponse> getBudgetByTripId(Authentication authentication, @PathVariable Long tripId) {

        return ResponseEntity.ok(budgetService.getBudgetByTripId(authentication.getName(), tripId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BudgetResponse> updateBudget(Authentication authentication, @PathVariable Long id,
                                                        @Valid @RequestBody BudgetUpdateRequest request) {

        return ResponseEntity.ok(budgetService.updateBudget(authentication.getName(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBudget(Authentication authentication, @PathVariable Long id) {

        budgetService.deleteBudget(authentication.getName(), id);

        return ResponseEntity.noContent().build();
    }
}
