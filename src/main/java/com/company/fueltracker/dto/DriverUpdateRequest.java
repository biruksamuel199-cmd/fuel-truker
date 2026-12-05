package com.company.fueltracker.dto;

import jakarta.validation.constraints.Size;

public record DriverUpdateRequest(
        @Size(max = 120, message = "Full name must be at most 120 characters")
        String fullName,

        @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
        String password,

        Boolean active
) {
}
