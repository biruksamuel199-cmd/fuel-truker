package com.company.fueltracker.dto;

import com.company.fueltracker.entity.FuelLog;

import java.math.BigDecimal;
import java.time.Instant;

public record FuelLogResponseDTO(
        Long id,
        Long truckId,
        String truckPlateNumber,
        String truckModel,
        Long driverId,
        String driverName,
        BigDecimal litersFilled,
        BigDecimal totalCost,
        BigDecimal odometerReading,
        String receiptImageUrl,
        String notes,
        Instant timestamp
) {
    public static FuelLogResponseDTO from(FuelLog log) {
        return new FuelLogResponseDTO(
                log.getId(),
                log.getTruck().getId(),
                log.getTruck().getPlateNumber(),
                log.getTruck().getModel(),
                log.getDriver().getId(),
                log.getDriver().getFullName(),
                log.getLitersFilled(),
                log.getTotalCost(),
                log.getOdometerReading(),
                log.getReceiptImageUrl(),
                log.getNotes(),
                log.getTimestamp()
        );
    }
}
