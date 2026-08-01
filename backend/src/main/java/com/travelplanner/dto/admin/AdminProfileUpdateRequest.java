package com.travelplanner.dto.admin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record AdminProfileUpdateRequest(@NotBlank @Size(max=100) String fullName, @NotBlank @Pattern(regexp="^[0-9+() -]{7,20}$") String phone, @Size(max=100) String department) { }
