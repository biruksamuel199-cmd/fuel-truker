package com.company.fueltracker.service;

import com.company.fueltracker.dto.FuelLogRequest;
import com.company.fueltracker.dto.FuelLogResponseDTO;
import com.company.fueltracker.entity.FuelLog;
import com.company.fueltracker.entity.Truck;
import com.company.fueltracker.entity.User;
import com.company.fueltracker.exception.InvalidOdometerException;
import com.company.fueltracker.exception.ResourceNotFoundException;
import com.company.fueltracker.repository.FuelLogRepository;
import com.company.fueltracker.repository.TruckRepository;
import com.company.fueltracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class FuelLogService {

    private final FuelLogRepository fuelLogRepository;
    private final TruckRepository truckRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    /**
     * Validates monotonic odometer progression and records the fuel fill-up atomically
     * with the truck's updated odometer reading.
     */
    @Transactional
    public FuelLogResponseDTO recordFuelLog(FuelLogRequest request, String authenticatedUsername) {
        Truck truck = truckRepository.findByIdForUpdate(request.truckId())
                .orElseThrow(() -> new ResourceNotFoundException("Truck not found with id: " + request.truckId()));

        if (!Boolean.TRUE.equals(truck.getActive())) {
            throw new IllegalArgumentException("Cannot log fuel for inactive truck: " + truck.getPlateNumber());
        }

        User driver = userRepository.findByUsernameIgnoreCase(authenticatedUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found: " + authenticatedUsername));

        BigDecimal submittedOdometer = request.odometerReading();
        BigDecimal currentOdometer = truck.getCurrentOdometer();
        if (submittedOdometer.compareTo(currentOdometer) <= 0) {
            throw new InvalidOdometerException(
                    String.format(
                            "Odometer reading (%s) must be strictly greater than current truck odometer (%s).",
                            submittedOdometer.stripTrailingZeros().toPlainString(),
                            currentOdometer.stripTrailingZeros().toPlainString()
                    )
            );
        }

        String sanitizedNotes = (request.notes() != null && !request.notes().isBlank())
                ? request.notes().trim()
                : null;
        String receiptUrl = (request.receiptImageUrl() != null && !request.receiptImageUrl().isBlank())
                ? request.receiptImageUrl().trim()
                : null;

        FuelLog log = FuelLog.builder()
                .truck(truck)
                .driver(driver)
                .litersFilled(request.litersFilled())
                .totalCost(request.totalCost())
                .odometerReading(submittedOdometer)
                .receiptImageUrl(receiptUrl)
                .notes(sanitizedNotes)
                .build();

        FuelLog saved = fuelLogRepository.save(log);
        truck.setCurrentOdometer(submittedOdometer);
        truckRepository.save(truck);

        return FuelLogResponseDTO.from(saved);
    }

    @Transactional
    public FuelLogResponseDTO recordFuelLogWithReceipt(
            Long truckId,
            BigDecimal litersFilled,
            BigDecimal totalCost,
            BigDecimal odometerReading,
            String notes,
            MultipartFile receiptFile,
            String authenticatedUsername) {
        String receiptUrl = null;
        if (receiptFile != null && !receiptFile.isEmpty()) {
            receiptUrl = fileStorageService.storeReceipt(receiptFile).url();
        }
        FuelLogRequest request = new FuelLogRequest(
                truckId,
                litersFilled,
                totalCost,
                odometerReading,
                receiptUrl,
                notes
        );
        return recordFuelLog(request, authenticatedUsername);
    }
}
