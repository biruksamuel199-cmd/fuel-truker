package com.company.fueltracker.dto;

import java.math.BigDecimal;
import java.util.List;

public record FleetSummaryResponseDTO(
        BigDecimal totalLiters,
        BigDecimal totalCost,
        long totalFills,
        List<TruckFuelSummaryDTO> truckSummaries
) {
}
