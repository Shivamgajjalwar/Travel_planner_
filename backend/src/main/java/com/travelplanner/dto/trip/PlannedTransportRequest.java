package com.travelplanner.dto.trip;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Getter @Setter @NoArgsConstructor
public class PlannedTransportRequest {
    @NotEmpty private List<String> transportTypes;
}
