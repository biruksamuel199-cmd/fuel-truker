package com.company.fueltracker.repository;

import com.company.fueltracker.entity.Truck;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TruckRepository extends JpaRepository<Truck, Long> {

    boolean existsByPlateNumberIgnoreCase(String plateNumber);

    boolean existsByPlateNumberIgnoreCaseAndIdNot(String plateNumber, Long id);

    List<Truck> findByActiveTrueOrderByPlateNumberAsc();

    List<Truck> findAllByOrderByPlateNumberAsc();

    /**
     * Acquires a row-level pessimistic write lock so concurrent fuel submissions
     * for the same truck serialize cleanly when validating and advancing odometer readings.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Truck t WHERE t.id = :id")
    Optional<Truck> findByIdForUpdate(@Param("id") Long id);
}
