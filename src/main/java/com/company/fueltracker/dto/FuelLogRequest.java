package com.company.fueltracker.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record FuelLogRequest(
        @NotNull(message = "Truck ID is required")
        Long truckId,

        @NotNull(message = "Liters filled is required")
        @Positive(message = "Liters filled must be greater than zero")
        BigDecimal litersFilled,

        @NotNull(message = "Total cost is required")
        @Positive(message = "Total cost must be greater than zero")
        BigDecimal totalCost,

        @NotNull(message = "Odometer reading is required")
        @Positive(message = "Odometer reading must be greater than zero")
        BigDecimal odometerReading,

        @Size(max = 500, message = "Receipt image URL must be at most 500 characters")
        String receiptImageUrl,

        @Size(max = 1000, message = "Notes must be at most 1000 characters")
        String notes
) {
}
