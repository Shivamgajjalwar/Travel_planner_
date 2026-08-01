package com.travelplanner.dto.expense;

import com.travelplanner.entity.ExpenseCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseResponse {

    private Long id;
    private Long tripId;
    private String title;
    private ExpenseCategory category;
    private BigDecimal amount;
    private LocalDate date;
    private String notes;
}
