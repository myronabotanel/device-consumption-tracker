package com.example.demo.services;

import com.example.demo.entities.Device;
import com.example.demo.entities.HourlyEnergyConsumption;
import com.example.demo.repositories.DeviceRepository;
import com.example.demo.repositories.HourlyConsumptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class MonitoringService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MonitoringService.class);

    @Autowired
    private HourlyConsumptionRepository hourlyConsumptionRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    /**
     * ✅ UPDATED: Procesează măsurătoare + returnează info pentru WebSocket
     */
    @Transactional
    public Map<String, Object> processMeasurementAndNotify(String timestamp, UUID deviceId, double measurementValue) {
        try {
            // Parse timestamp
            LocalDateTime measurementTime = LocalDateTime.parse(timestamp, DateTimeFormatter.ISO_DATE_TIME);

            // rotunjim la ora exacta
            LocalDateTime hourTimestamp = measurementTime.withMinute(0).withSecond(0).withNano(0);

            LOGGER.info("Processing measurement for device {} at hour {}: {} kWh",
                    deviceId, hourTimestamp, measurementValue);

            // cautam ebtry pt aceasta ora
            Optional<HourlyEnergyConsumption> existingOpt =
                    hourlyConsumptionRepository.findByDeviceIdAndTimestamp(deviceId, hourTimestamp);

            double newTotal;
            if (existingOpt.isPresent()) {
                // adaugam totalul existent
                HourlyEnergyConsumption existing = existingOpt.get();
                newTotal = existing.getTotalConsumption() + measurementValue;
                existing.setTotalConsumption(newTotal);
                hourlyConsumptionRepository.save(existing);
                LOGGER.info("✅ Updated hourly consumption: {} kWh (added {})", newTotal, measurementValue);
            } else {
                // cream entry nou pt aceasta ora
                newTotal = measurementValue;
                HourlyEnergyConsumption newEntry = new HourlyEnergyConsumption(
                        deviceId,
                        hourTimestamp,
                        measurementValue
                );
                hourlyConsumptionRepository.save(newEntry);
                LOGGER.info("✅ Created new hourly consumption entry: {} kWh", measurementValue);
            }

            // verificam depasirea max
            Map<String, Object> result = new HashMap<>();
            result.put("deviceId", deviceId.toString());
            result.put("timestamp", hourTimestamp.toString());
            result.put("measurementValue", measurementValue);
            result.put("hourlyTotal", newTotal);

            Optional<Device> deviceOpt = deviceRepository.findById(deviceId);
            if (deviceOpt.isPresent() && deviceOpt.get().getMaxConsumption() != null) {
                Float maxConsumption = deviceOpt.get().getMaxConsumption();
                result.put("maxConsumption", maxConsumption);

                if (newTotal > maxConsumption) {
                    result.put("alert", true);
                    LOGGER.warn("⚠️ Device {} exceeded max consumption! Current: {} kWh, Max: {} kWh",
                            deviceId, newTotal, maxConsumption);
                } else {
                    result.put("alert", false);
                }
            }

            return result;

        } catch (Exception e) {
            LOGGER.error("❌ Error processing measurement", e);
            throw new RuntimeException("Failed to process measurement", e);
        }
    }

    /**
     * Returneaza consumul pentru o zi intreaga (24 de ore)
     */
    public List<HourlyEnergyConsumption> getConsumptionForDay(UUID deviceId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        LOGGER.info("Fetching consumption for device {} on {}", deviceId, date);

        List<HourlyEnergyConsumption> results = hourlyConsumptionRepository.findByDeviceIdAndDay(
                deviceId, startOfDay, endOfDay
        );

        LOGGER.info("Found {} hourly records", results.size());
        return results;
    }

    /**
     * sincronizare device din alte microservicii
     */
    @Transactional
    public void syncDevice(UUID deviceId, String name, Float maxConsumption) {
        Optional<Device> existing = deviceRepository.findById(deviceId);

        if (existing.isPresent()) {
            LOGGER.info("🔄 Device {} already exists, updating...", deviceId);
            Device device = existing.get();
            device.setName(name);
            device.setMaxConsumption(maxConsumption);
            deviceRepository.save(device);
        } else {
            LOGGER.info("➕ Creating new device {}", deviceId);
            Device device = new Device(deviceId, name, maxConsumption);
            deviceRepository.save(device);
        }
    }
}