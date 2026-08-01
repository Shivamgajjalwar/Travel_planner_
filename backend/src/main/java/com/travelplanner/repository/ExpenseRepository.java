package com.travelplanner.repository;

import com.travelplanner.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByTripIdOrderByDateDesc(Long tripId);
    long countByTripId(Long tripId);

    /**
     * Computed in the database rather than by loading every Expense into
     * memory and summing in Java - stays fast as expense history grows,
     * and coalesce() guarantees 0 instead of null for a brand-new budget.
     */
    @Query("select coalesce(sum(e.amount), 0) from Expense e where e.budget.id = :budgetId")
    BigDecimal sumAmountByBudgetId(@Param("budgetId") Long budgetId);
}
