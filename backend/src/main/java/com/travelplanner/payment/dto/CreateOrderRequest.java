package com.travelplanner.payment.dto;
import jakarta.validation.constraints.*;
import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal;
@Getter @Setter public class CreateOrderRequest { @NotNull private Long tripId; @NotNull @DecimalMin(value="0.01") private BigDecimal amount; @NotBlank @Pattern(regexp="[A-Za-z]{3}") private String currency; }
