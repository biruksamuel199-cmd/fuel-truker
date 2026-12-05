package com.company.fueltracker.dto;

import com.company.fueltracker.entity.Truck;

import java.math.BigDecimal;
import java.time.Instant;

public record TruckResponse(
        Long id,
        String plateNumber,
        String model,
        BigDecimal tankCapacityLiters,
        BigDecimal currentOdometer,
        Boolean active,
        Instant createdAt
) {
    public static TruckResponse from(Truck truck) {
        return new TruckResponse(
                truck.getId(),
                truck.getPlateNumber(),
                truck.getModel(),
                truck.getTankCapacityLiters(),
                truck.getCurrentOdometer(),
                truck.getActive(),
                truck.getCreatedAt()
        );
    }
}
