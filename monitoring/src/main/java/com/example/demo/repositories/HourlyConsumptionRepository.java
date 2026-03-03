package com.example.demo.repositories;


import com.example.demo.entities.HourlyEnergyConsumption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HourlyConsumptionRepository extends JpaRepository<HourlyEnergyConsumption, UUID> {

    Optional<HourlyEnergyConsumption> findByDeviceIdAndTimestamp(UUID deviceId, LocalDateTime timestamp);

    @Query("SELECT h FROM HourlyEnergyConsumption h " +
            "WHERE h.deviceId = :deviceId " +
            "AND h.timestamp >= :startOfDay " +
            "AND h.timestamp < :endOfDay " +
            "ORDER BY h.timestamp ASC")
    List<HourlyEnergyConsumption> findByDeviceIdAndDay(
            @Param("deviceId") UUID deviceId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );
}