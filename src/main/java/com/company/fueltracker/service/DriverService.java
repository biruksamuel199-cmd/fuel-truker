package com.company.fueltracker.service;

import com.company.fueltracker.dto.DriverRequest;
import com.company.fueltracker.dto.DriverResponse;
import com.company.fueltracker.dto.DriverUpdateRequest;
import com.company.fueltracker.entity.Role;
import com.company.fueltracker.entity.User;
import com.company.fueltracker.exception.DuplicateResourceException;
import com.company.fueltracker.exception.ResourceNotFoundException;
import com.company.fueltracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<DriverResponse> listDrivers() {
        return userRepository.findByRoleOrderByFullNameAsc(Role.DRIVER)
                .stream()
                .map(DriverResponse::from)
                .toList();
    }

    @Transactional
    public DriverResponse createDriver(DriverRequest request) {
        String normalizedUsername = request.username().trim().toLowerCase();
        if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            throw new DuplicateResourceException("Username '" + normalizedUsername + "' is already taken.");
        }

        User driver = User.builder()
                .fullName(request.fullName().trim())
                .username(normalizedUsername)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.DRIVER)
                .active(Boolean.TRUE)
                .build();

        return DriverResponse.from(userRepository.save(driver));
    }

    @Transactional
    public DriverResponse updateDriver(Long id, DriverUpdateRequest request) {
        User driver = findDriverById(id);

        if (request.fullName() != null && !request.fullName().isBlank()) {
            driver.setFullName(request.fullName().trim());
        }
        if (request.password() != null && !request.password().isBlank()) {
            driver.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        if (request.active() != null) {
            driver.setActive(request.active());
        }

        return DriverResponse.from(userRepository.save(driver));
    }

    @Transactional
    public DriverResponse setDriverActive(Long id, boolean active) {
        User driver = findDriverById(id);
        driver.setActive(active);
        return DriverResponse.from(userRepository.save(driver));
    }

    private User findDriverById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));
        if (user.getRole() != Role.DRIVER) {
            throw new IllegalArgumentException("User id " + id + " is not a driver account.");
        }
        return user;
    }
}
