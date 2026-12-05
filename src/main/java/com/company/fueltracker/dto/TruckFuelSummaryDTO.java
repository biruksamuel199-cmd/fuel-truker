package com.company.fueltracker.dto;

import java.math.BigDecimal;

public record TruckFuelSummaryDTO(
        Long truckId,
        String plateNumber,
        String model,
        Long fillCount,
        BigDecimal totalLiters,
        BigDecimal totalCost,
        BigDecimal latestOdometer
) {
}
