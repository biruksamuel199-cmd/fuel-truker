package com.company.fueltracker.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TruckRequest(
        @NotBlank(message = "Plate number is required")
        @Size(max = 30, message = "Plate number must be at most 30 characters")
        String plateNumber,

        @NotBlank(message = "Model is required")
        @Size(max = 100, message = "Model must be at most 100 characters")
        String model,

        @NotNull(message = "Tank capacity is required")
        @Positive(message = "Tank capacity must be greater than zero")
        BigDecimal tankCapacityLiters,

        @NotNull(message = "Current odometer is required")
        @DecimalMin(value = "0.00", message = "Current odometer cannot be negative")
        BigDecimal currentOdometer,

        Boolean active
) {
}
