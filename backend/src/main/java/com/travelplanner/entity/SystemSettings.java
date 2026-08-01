package com.travelplanner.entity;
import jakarta.persistence.*;
import lombok.*;
@Entity @Table(name = "system_settings") @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SystemSettings {
    @Id private Long id;
    @Column(nullable = false) private String applicationName;
    @Column(nullable = false) private String supportEmail;
    @Column(nullable = false, length = 10) private String defaultCurrency;
    @Column(nullable = false) private String defaultTimeZone;
    @Column(nullable = false) private Boolean allowUserRegistration;
    @Column(nullable = false) private Boolean maintenanceMode;
}
