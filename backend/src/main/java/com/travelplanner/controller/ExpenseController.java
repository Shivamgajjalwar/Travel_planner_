package com.travelplanner.controller;

import com.travelplanner.dto.expense.ExpenseRequest;
import com.travelplanner.dto.expense.ExpenseResponse;
import com.travelplanner.service.interfaces.ExpenseService;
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

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> addExpense(Authentication authentication, @Valid @RequestBody ExpenseRequest request) {

        ExpenseResponse response = expenseService.addExpense(authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<List<ExpenseResponse>> getExpensesByTripId(Authentication authentication, @PathVariable Long tripId) {

        return ResponseEntity.ok(expenseService.getExpensesByTripId(authentication.getName(), tripId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> updateExpense(Authentication authentication, @PathVariable Long id,
                                                          @Valid @RequestBody ExpenseRequest request) {

        return ResponseEntity.ok(expenseService.updateExpense(authentication.getName(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(Authentication authentication, @PathVariable Long id) {

        expenseService.deleteExpense(authentication.getName(), id);

        return ResponseEntity.noContent().build();
    }
}
