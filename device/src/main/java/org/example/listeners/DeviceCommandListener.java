package org.example.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dtos.DeviceDetailsDTO;
import org.example.entities.Device;
import org.example.services.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class DeviceCommandListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceCommandListener.class);

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * ✅ SOLUȚIA: Primim mesajul ca Map direct (Spring face conversia automat)
     * dar trebuie să avem MessageConverter configurat corect în RabbitMQConfig
     */
    @RabbitListener(queues = "device.command.queue")
    @SendTo  // Returnează automat răspunsul în reply-to queue
    public Map<String, Object> handleDeviceCommand(@Payload Map<String, Object> command) {
        try {
            LOGGER.info("📥 Received device command: {}", command);

            String action = (String) command.get("action");
            LOGGER.info("📥 Processing action: {}", action);

            switch (action) {
                case "GET_ALL_DEVICES":
                    return handleGetAllDevices();

                case "CREATE_DEVICE":
                    return handleCreateDevice(command);

                case "UPDATE_DEVICE":
                    return handleUpdateDevice(command);

                case "DELETE_DEVICE":
                    return handleDeleteDevice(command);

                case "ASSIGN_DEVICE":
                    return handleAssignDevice(command);

                case "UNASSIGN_DEVICE":
                    return handleUnassignDevice(command);

                case "GET_USER_DEVICES":
                    return handleGetUserDevices(command);

                default:
                    LOGGER.warn("⚠️ Unknown action: {}", action);
                    return Map.of(
                            "success", false,
                            "error", "Unknown action: " + action
                    );
            }

        } catch (Exception e) {
            LOGGER.error("❌ Failed to process device command", e);
            return Map.of(
                    "success", false,
                    "error", e.getMessage()
            );
        }
    }

    private Map<String, Object> handleGetAllDevices() {
        var devices = deviceService.findAll();

        List<Map<String, Object>> devicesList = devices.stream()
                .map(dto -> {
                    Map<String, Object> deviceMap = new HashMap<>();
                    deviceMap.put("id", dto.getId().toString());
                    deviceMap.put("name", dto.getName());
                    deviceMap.put("maxConsumption", dto.getMaxConsumption());
                    return deviceMap;
                })
                .collect(Collectors.toList());

        LOGGER.info("✅ Returning {} devices", devicesList.size());
        return Map.of(
                "success", true,
                "devices", devicesList
        );
    }

    private Map<String, Object> handleCreateDevice(Map<String, Object> command) {
        String name = (String) command.get("name");

        // ✅ IMPORTANT: Convertim corect Number la Float
        Object maxConsObj = command.get("maxConsumption");
        Float maxConsumption = null;
        if (maxConsObj != null) {
            if (maxConsObj instanceof Number) {
                maxConsumption = ((Number) maxConsObj).floatValue();
            } else if (maxConsObj instanceof String) {
                maxConsumption = Float.parseFloat((String) maxConsObj);
            }
        }

        DeviceDetailsDTO newDeviceDTO = new DeviceDetailsDTO();
        newDeviceDTO.setName(name);
        newDeviceDTO.setMaxConsumption(maxConsumption);

        UUID deviceId = deviceService.insertDevice(newDeviceDTO);

        LOGGER.info("✅ Device created with id {}", deviceId);
        return Map.of(
                "success", true,
                "deviceId", deviceId.toString()
        );
    }

    private Map<String, Object> handleUpdateDevice(Map<String, Object> command) {
        UUID updateId = UUID.fromString((String) command.get("deviceId"));
        String updateName = (String) command.get("name");

        Object maxConsObj = command.get("maxConsumption");
        Float updateConsumption = null;
        if (maxConsObj != null) {
            if (maxConsObj instanceof Number) {
                updateConsumption = ((Number) maxConsObj).floatValue();
            } else if (maxConsObj instanceof String) {
                updateConsumption = Float.parseFloat((String) maxConsObj);
            }
        }

        DeviceDetailsDTO updateDeviceDTO = new DeviceDetailsDTO();
        updateDeviceDTO.setName(updateName);
        updateDeviceDTO.setMaxConsumption(updateConsumption);

        deviceService.updateDevice(updateId, updateDeviceDTO);

        LOGGER.info("✅ Device {} updated", updateId);
        return Map.of("success", true);
    }

    private Map<String, Object> handleDeleteDevice(Map<String, Object> command) {
        UUID deleteId = UUID.fromString((String) command.get("deviceId"));
        deviceService.deleteDeviceById(deleteId);

        LOGGER.info("✅ Device {} deleted", deleteId);
        return Map.of("success", true);
    }

    private Map<String, Object> handleAssignDevice(Map<String, Object> command) {
        UUID userId = UUID.fromString((String) command.get("userId"));
        UUID assignDeviceId = UUID.fromString((String) command.get("deviceId"));

        deviceService.assignDeviceToUser(assignDeviceId, userId);

        LOGGER.info("✅ Device {} assigned to user {}", assignDeviceId, userId);
        return Map.of("success", true);
    }

    private Map<String, Object> handleUnassignDevice(Map<String, Object> command) {
        UUID unassignDeviceId = UUID.fromString((String) command.get("deviceId"));

        deviceService.unassignDevice(unassignDeviceId);

        LOGGER.info("✅ Device {} unassigned", unassignDeviceId);
        return Map.of("success", true);
    }

    private Map<String, Object> handleGetUserDevices(Map<String, Object> command) {
        UUID getUserId = UUID.fromString((String) command.get("userId"));

        List<Device> userDevices = deviceService.getDevicesByUser(getUserId);

        List<Map<String, Object>> userDevicesList = userDevices.stream()
                .map(device -> {
                    Map<String, Object> deviceMap = new HashMap<>();
                    deviceMap.put("id", device.getId().toString());
                    deviceMap.put("name", device.getName());
                    deviceMap.put("maxConsumption", device.getMaxConsumption());
                    if (device.getUserId() != null) {
                        deviceMap.put("userId", device.getUserId().toString());
                    }
                    return deviceMap;
                })
                .collect(Collectors.toList());

        LOGGER.info("✅ Returning {} devices for user {}", userDevicesList.size(), getUserId);
        return Map.of(
                "success", true,
                "devices", userDevicesList
        );
    }
}