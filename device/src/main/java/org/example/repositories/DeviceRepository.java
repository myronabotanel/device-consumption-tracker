package org.example.repositories;

import org.example.entities.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeviceRepository extends JpaRepository<Device, UUID> {

    List<Device> findByName(String name);

    @Query("SELECT d FROM Device d WHERE d.name = :name AND d.maxConsumption > :threshold")
    Optional<Device> findHighConsumptionDevice(@Param("name") String name, @Param("threshold") Double threshold);

    List<Device> findByUserId(UUID userId);

    List<Device> findByUserIdIsNull();
}
