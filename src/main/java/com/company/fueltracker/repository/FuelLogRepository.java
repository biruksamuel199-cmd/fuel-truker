package com.company.fueltracker.repository;

import com.company.fueltracker.dto.TruckFuelSummaryDTO;
import com.company.fueltracker.entity.FuelLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface FuelLogRepository extends JpaRepository<FuelLog, Long> {

    @Query("SELECT new com.company.fueltracker.dto.TruckFuelSummaryDTO(" +
           "t.id, t.plateNumber, t.model, COUNT(f.id), SUM(f.litersFilled), SUM(f.totalCost), MAX(f.odometerReading)) " +
           "FROM FuelLog f JOIN f.truck t " +
           "WHERE f.timestamp >= :start AND f.timestamp < :end " +
           "AND (:truckId IS NULL OR t.id = :truckId) " +
           "GROUP BY t.id, t.plateNumber, t.model " +
           "ORDER BY SUM(f.totalCost) DESC")
    List<TruckFuelSummaryDTO> getFleetSummaryByDateRange(
            @Param("start") Instant start,
            @Param("end") Instant end,
            @Param("truckId") Long truckId);

    @Query(
            value = "SELECT f FROM FuelLog f JOIN FETCH f.truck t JOIN FETCH f.driver d " +
                    "WHERE f.timestamp >= :start AND f.timestamp < :end " +
                    "AND (:truckId IS NULL OR t.id = :truckId) " +
                    "ORDER BY f.timestamp DESC",
            countQuery = "SELECT COUNT(f) FROM FuelLog f " +
                         "WHERE f.timestamp >= :start AND f.timestamp < :end " +
                         "AND (:truckId IS NULL OR f.truck.id = :truckId)"
    )
    Page<FuelLog> findFilteredLogs(
            @Param("start") Instant start,
            @Param("end") Instant end,
            @Param("truckId") Long truckId,
            Pageable pageable);

    @Query("SELECT f FROM FuelLog f JOIN FETCH f.truck t JOIN FETCH f.driver d " +
           "WHERE f.timestamp >= :start AND f.timestamp < :end " +
           "AND (:truckId IS NULL OR t.id = :truckId) " +
           "ORDER BY f.timestamp DESC")
    List<FuelLog> findAllFilteredForExport(
            @Param("start") Instant start,
            @Param("end") Instant end,
            @Param("truckId") Long truckId);
}
