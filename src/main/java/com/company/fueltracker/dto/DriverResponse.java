package com.company.fueltracker.dto;

import com.company.fueltracker.entity.Role;
import com.company.fueltracker.entity.User;

import java.time.Instant;

public record DriverResponse(
        Long id,
        String fullName,
        String username,
        Role role,
        Boolean active,
        Instant createdAt
) {
    public static DriverResponse from(User user) {
        return new DriverResponse(
                user.getId(),
                user.getFullName(),
                user.getUsername(),
                user.getRole(),
                user.getActive(),
                user.getCreatedAt()
        );
    }
}
