package com.example.demo.listeners;

import com.example.demo.config.RabbitMQConfig;
import com.example.demo.entities.Device;
import com.example.demo.repositories.DeviceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class SyncEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncEventListener.class);

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @RabbitListener(queues = RabbitMQConfig.MONITORING_SYNC_QUEUE)
    public void handleSyncEvent(String message) {
        try {
            Map<String, Object> event = objectMapper.readValue(message, Map.class);
            String eventType = (String) event.get("eventType");

            LOGGER.info("📥 Monitoring-service received sync event: {}", eventType);
            LOGGER.debug("📋 Event details: {}", message);

            if (eventType != null && eventType.startsWith("DEVICE_")) {
                handleDeviceEvent(eventType, event);
            }
            else if (eventType != null && eventType.startsWith("USER_")) {
                LOGGER.debug("ℹ️ Ignoring user event {} (Monitoring doesn't store users)", eventType);
            }
            else {
                LOGGER.warn("⚠️ Unknown event type: {}", eventType);
            }

        } catch (Exception e) {
            LOGGER.error("❌ Failed to process sync event: {}", message, e);
        }
    }

    /**
     * 📱 Procesare evenimente DEVICE
     */
    private void handleDeviceEvent(String eventType, Map<String, Object> event) {
        try {
            // ⚠️ IMPORTANT: Folosim "id" (consistent cu toate serviciile)
            UUID deviceId = UUID.fromString((String) event.get("id"));

            switch (eventType) {
                case "DEVICE_CREATED":
                case "DEVICE_UPDATED":
                    // Extragem datele device-ului
                    String description = (String) event.get("description");
                    if (description == null) {
                        description = (String) event.get("name");  // fallback
                    }

                    Number maxConsumptionNum = (Number) event.get("maxHourlyConsumption");
                    if (maxConsumptionNum == null) {
                        maxConsumptionNum = (Number) event.get("maxConsumption");  // fallback
                    }

                    Float maxConsumption = (maxConsumptionNum != null)
                            ? maxConsumptionNum.floatValue()
                            : null;

                    // sincronizam device cu tabela locala
                    Optional<Device> existing = deviceRepository.findById(deviceId);

                    if (existing.isPresent()) {
                        // UPDATE
                        Device device = existing.get();
                        device.setName(description);
                        device.setMaxConsumption(maxConsumption);
                        deviceRepository.save(device);
                        LOGGER.info("🔄 Device {} updated in Monitoring-service DB (name={}, maxConsumption={})",
                                deviceId, description, maxConsumption);
                    } else {
                        // CREATE
                        Device device = new Device(deviceId, description, maxConsumption);
                        deviceRepository.save(device);
                        LOGGER.info("✅ Device {} created in Monitoring-service DB (name={}, maxConsumption={})",
                                deviceId, description, maxConsumption);
                    }
                    break;

                case "DEVICE_DELETED":
                    // Ștergem device-ul din tabela loc
                    if (deviceRepository.existsById(deviceId)) {
                        deviceRepository.deleteById(deviceId);
                        LOGGER.info("🗑️ Device {} deleted from Monitoring-service DB", deviceId);
                    } else {
                        LOGGER.warn("⚠️ Device {} not found for deletion", deviceId);
                    }
                    break;

                default:
                    LOGGER.warn("⚠️ Unknown device event type: {}", eventType);
            }

        } catch (Exception e) {
            LOGGER.error("❌ Error handling device event: {}", eventType, e);
            LOGGER.error("Event data: {}", event);
        }
    }
}