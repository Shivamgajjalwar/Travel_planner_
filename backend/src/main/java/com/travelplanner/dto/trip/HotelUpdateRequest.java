package com.travelplanner.dto.trip;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor
public class HotelUpdateRequest {
    @NotBlank private String hotelName;
    private String hotelAddress;
    private BigDecimal hotelCost;
}
