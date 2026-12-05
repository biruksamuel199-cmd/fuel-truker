package com.company.fueltracker.dto;

import com.company.fueltracker.entity.Role;

public record LoginResponse(
        String token,
        String username,
        String fullName,
        Role role
) {
}
