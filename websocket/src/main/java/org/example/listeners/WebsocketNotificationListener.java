package org.example.listeners;

import org.example.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;


@Component
public class WebsocketNotificationListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(WebsocketNotificationListener.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @RabbitListener(queues = RabbitMQConfig.MEASUREMENT_QUEUE)
    public void handleMeasurementUpdate(Map<String, Object> payload) {
        Object deviceId = payload.get("deviceId");
        if (deviceId == null) {
            LOGGER.warn("Received measurement update without deviceId: {}", payload);
            return;
        }

        String destination = "/topic/device/" + deviceId;
        messagingTemplate.convertAndSend(destination, payload);
        LOGGER.info("Forwarded measurement update to {}: {}", destination, payload);
    }

    @RabbitListener(queues = RabbitMQConfig.ALERT_QUEUE)
    public void handleOverconsumptionAlert(Map<String, Object> payload) {
        Object deviceId = payload.get("deviceId");
        if (deviceId == null) {
            LOGGER.warn("Received alert without deviceId: {}", payload);
            return;
        }

        // Compatibilitate cu frontend-ul existent
        String deviceTopic = "/topic/device/" + deviceId + "/alert";
        messagingTemplate.convertAndSend(deviceTopic, payload);

        // Topic generic pentru alerte (după cerință)
        String alertTopic = "/topic/alerts/" + deviceId;
        String alertAll = "/topic/alerts/all";
        messagingTemplate.convertAndSend(alertTopic, payload);
        messagingTemplate.convertAndSend(alertAll, payload);

        LOGGER.info("Forwarded alert to {}, {} and {}: {}", deviceTopic, alertTopic, alertAll, payload);
    }
}
