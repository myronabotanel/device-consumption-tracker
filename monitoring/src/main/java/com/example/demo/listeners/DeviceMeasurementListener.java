package com.example.demo.listeners;

import com.example.demo.config.RabbitMQConfig;
import com.example.demo.services.MonitoringService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/**
 * Listener pentru masuratorile primite din simulator.
 * Proceseaza, persista si publica notificari catre websocket-service prin RabbitMQ.
 */
@Component
public class DeviceMeasurementListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceMeasurementListener.class);

    @Value("${ingest.queue:device.measurements.queue}")
    private String ingestQueue;

    @Autowired
    private MonitoringService monitoringService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = "${ingest.queue:device.measurements.queue}")
    public void handleMeasurement(String message) {
        try {
            LOGGER.info("Received measurement: {}", message);

            // Parse JSON: {timestamp, deviceId, measurementValue}
            Map<String, Object> data = objectMapper.readValue(message, Map.class);

            String timestamp = (String) data.get("timestamp");

            // Handle both String and Integer deviceId
            UUID deviceId;
            Object deviceIdObj = data.get("deviceId");
            if (deviceIdObj instanceof String) {
                deviceId = UUID.fromString((String) deviceIdObj);
            } else if (deviceIdObj instanceof Integer) {
                deviceId = UUID.nameUUIDFromBytes(deviceIdObj.toString().getBytes());
            } else {
                throw new IllegalArgumentException("Invalid deviceId type");
            }

            double value = ((Number) data.get("measurementValue")).doubleValue();

            // proceseaza masuratoarea si obtine rezultatul
            Map<String, Object> result = monitoringService.processMeasurementAndNotify(timestamp, deviceId, value);

            // publica update catre websocket-service
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.WEBSOCKET_EXCHANGE,
                    RabbitMQConfig.ROUTING_MEASUREMENT,
                    result
            );

            LOGGER.info("Published measurement update to {} with key {} for device {}",
                    RabbitMQConfig.WEBSOCKET_EXCHANGE, RabbitMQConfig.ROUTING_MEASUREMENT, deviceId);

            // verifica depasirea max si trimite alerta
            if (result.containsKey("alert") && (Boolean) result.get("alert")) {
                Map<String, Object> alert = Map.of(
                        "type", "MAX_CONSUMPTION_EXCEEDED",
                        "deviceId", deviceId.toString(),
                        "timestamp", timestamp,
                        "currentConsumption", result.get("hourlyTotal"),
                        "maxConsumption", result.get("maxConsumption"),
                        "message", "Device exceeded maximum hourly consumption!"
                );

                rabbitTemplate.convertAndSend(
                        RabbitMQConfig.WEBSOCKET_EXCHANGE,
                        RabbitMQConfig.ROUTING_ALERT,
                        alert
                );

                LOGGER.warn("ALERT published for device {} (routing {})", deviceId, RabbitMQConfig.ROUTING_ALERT);
            }

        } catch (Exception e) {
            LOGGER.error("Failed to process measurement: {}", message, e);
        }
    }
}
