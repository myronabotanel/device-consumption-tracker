package org.example.services;

import org.example.config.RabbitMQConfig;
import org.example.dtos.DeviceDTO;
import org.example.dtos.DeviceDetailsDTO;
import org.example.dtos.builders.DeviceBuilder;
import org.example.entities.Device;
import org.example.handlers.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.example.repositories.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
@EnableRabbit
public class DeviceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);

    private final DeviceRepository deviceRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    // ========== METODE PENTRU PUBLICARE EVENIMENTE DEVICE ==========

    /**
     * Publică eveniment DEVICE_CREATED/UPDATED
     */
    private void publishDeviceSyncEvent(String eventType, Device device) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("id", device.getId().toString());
            event.put("description", device.getName());
            event.put("address", "N/A");
            event.put("maxHourlyConsumption", device.getMaxConsumption());

            rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_EXCHANGE, "", event);

            LOGGER.info("📢 Device-service published {} event for device {}", eventType, device.getId());
        } catch (Exception e) {
            LOGGER.error("❌ Failed to publish device sync event", e);
        }
    }

    /**
     * Publică eveniment DEVICE_DELETED
     */
    private void publishDeviceDeletedEvent(UUID deviceId) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "DEVICE_DELETED");
            event.put("id", deviceId.toString());  // ✅ FIX: "id" nu "deviceId"

            rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_EXCHANGE, "", event);

            LOGGER.info("📢 Device-service published DEVICE_DELETED event for device {}", deviceId);
        } catch (Exception e) {
            LOGGER.error("❌ Failed to publish device deleted event", e);
        }
    }

    // ========== DEVICE CRUD OPERATIONS ==========

    public List<DeviceDTO> findAll() {
        List<Device> devices = deviceRepository.findAll();
        return devices.stream()
                .map(DeviceBuilder::toDeviceDTO)
                .collect(Collectors.toList());
    }

    public DeviceDetailsDTO findDeviceById(UUID id) {
        Optional<Device> device = deviceRepository.findById(id);
        if (!device.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }
        return DeviceBuilder.toDeviceDetailsDTO(device.get());
    }


    public UUID insertDevice(DeviceDetailsDTO deviceDTO) {
        Device device = DeviceBuilder.toEntity(deviceDTO);
        device = deviceRepository.save(device);
        LOGGER.info("Device with id {} was added", device.getId());

        publishDeviceSyncEvent("DEVICE_CREATED", device);

        return device.getId();
    }


    public UUID updateDevice(UUID id, DeviceDetailsDTO deviceDTO) {
        Device existingDevice = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id));

        existingDevice.setName(deviceDTO.getName());
        existingDevice.setMaxConsumption(deviceDTO.getMaxConsumption());

        Device updatedDevice = deviceRepository.save(existingDevice);
        LOGGER.info("Device with id {} was updated", updatedDevice.getId());

        publishDeviceSyncEvent("DEVICE_UPDATED", updatedDevice);

        return updatedDevice.getId();
    }


    public void deleteDeviceById(UUID id) {
        Device device = deviceRepository.findById(id).orElse(null);

        if (device != null) {
            deviceRepository.delete(device);
            LOGGER.info("Device with id {} was deleted", id);

            publishDeviceDeletedEvent(id);
        } else {
            LOGGER.warn("Device with id {} not found for deletion", id);
        }
    }

    // ========== USER-DEVICE MANAGEMENT ==========

    public void assignDeviceToUser(UUID deviceId, UUID userId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));
        device.setUserId(userId);
        deviceRepository.save(device);
        LOGGER.info("Device {} assigned to user {}", deviceId, userId);
    }

    public void unassignDevice(UUID deviceId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));
        device.setUserId(null);
        deviceRepository.save(device);
        LOGGER.info("Device {} unassigned from user", deviceId);
    }

    public List<Device> getDevicesByUser(UUID userId) {
        return deviceRepository.findByUserId(userId);
    }

    public void deleteAllDevicesForUser(UUID userId) {
        List<Device> userDevices = deviceRepository.findByUserId(userId);
        for (Device device : userDevices) {
            device.setUserId(null);
        }
        deviceRepository.saveAll(userDevices);
        LOGGER.info("Unassigned all devices for user {}", userId);
    }
}