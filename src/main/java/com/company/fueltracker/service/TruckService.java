package com.company.fueltracker.service;

import com.company.fueltracker.dto.TruckRequest;
import com.company.fueltracker.dto.TruckResponse;
import com.company.fueltracker.entity.Truck;
import com.company.fueltracker.exception.DuplicateResourceException;
import com.company.fueltracker.exception.ResourceNotFoundException;
import com.company.fueltracker.repository.TruckRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TruckService {

    private final TruckRepository truckRepository;

    @Transactional(readOnly = true)
    public List<TruckResponse> listTrucks(boolean includeInactive) {
        List<Truck> trucks = includeInactive
                ? truckRepository.findAllByOrderByPlateNumberAsc()
                : truckRepository.findByActiveTrueOrderByPlateNumberAsc();
        return trucks.stream().map(TruckResponse::from).toList();
    }

    @Transactional
    public TruckResponse createTruck(TruckRequest request) {
        String normalizedPlate = request.plateNumber().trim().toUpperCase();
        if (truckRepository.existsByPlateNumberIgnoreCase(normalizedPlate)) {
            throw new DuplicateResourceException("A truck with plate number '" + normalizedPlate + "' already exists.");
        }

        Truck truck = Truck.builder()
                .plateNumber(normalizedPlate)
                .model(request.model().trim())
                .tankCapacityLiters(request.tankCapacityLiters())
                .currentOdometer(request.currentOdometer())
                .active(request.active() != null ? request.active() : Boolean.TRUE)
                .build();

        return TruckResponse.from(truckRepository.save(truck));
    }

    @Transactional
    public TruckResponse updateTruck(Long id, TruckRequest request) {
        Truck truck = truckRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Truck not found with id: " + id));

        String normalizedPlate = request.plateNumber().trim().toUpperCase();
        if (truckRepository.existsByPlateNumberIgnoreCaseAndIdNot(normalizedPlate, id)) {
            throw new DuplicateResourceException("Another truck already uses plate number '" + normalizedPlate + "'.");
        }

        truck.setPlateNumber(normalizedPlate);
        truck.setModel(request.model().trim());
        truck.setTankCapacityLiters(request.tankCapacityLiters());
        truck.setCurrentOdometer(request.currentOdometer());
        if (request.active() != null) {
            truck.setActive(request.active());
        }

        return TruckResponse.from(truckRepository.save(truck));
    }

    @Transactional
    public TruckResponse setTruckActive(Long id, boolean active) {
        Truck truck = truckRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Truck not found with id: " + id));
        truck.setActive(active);
        return TruckResponse.from(truckRepository.save(truck));
    }
}
