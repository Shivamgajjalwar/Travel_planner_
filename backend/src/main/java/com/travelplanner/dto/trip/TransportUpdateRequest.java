package com.travelplanner.dto.trip;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor
public class TransportUpdateRequest {
    @NotBlank private String transportType;
    @NotBlank private String origin;
    @NotNull @FutureOrPresent private LocalDate travelDate;
    @NotNull @Min(1) private Integer travellers;
    private BigDecimal transportCost;
}
