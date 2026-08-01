package com.travelplanner.dto.trip;

import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor
public class ReviewTripRequest {
    @DecimalMin(value = "0.0", inclusive = true) private BigDecimal budget;
}
