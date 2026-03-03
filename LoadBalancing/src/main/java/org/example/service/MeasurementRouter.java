package org.example.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MeasurementRouter {

    private static final Logger LOGGER = LoggerFactory.getLogger(MeasurementRouter.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${lb.buckets:3}")
    private int buckets;

    public MeasurementRouter(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Consumă direct payload-ul JSON ca Map (converter-ul Jackson e configurat).
     */
    @RabbitListener(queues = RabbitConfig.INPUT_QUEUE)
    public void handle(Map<String, Object> payload) {
        try {
            Object deviceObj = payload.get("deviceId");
            if (deviceObj == null) {
                LOGGER.warn("Message without deviceId: {}", payload);
                return;
            }
            String deviceId = deviceObj.toString();
            int bucket = Math.floorMod(deviceId.hashCode(), buckets);
            String targetQueue = RabbitConfig.INGEST_PREFIX + bucket;

            rabbitTemplate.convertAndSend(targetQueue, payload);
            LOGGER.info("Routed device {} to {}", deviceId, targetQueue);
        } catch (Exception e) {
            LOGGER.error("Failed to route message: {}", payload, e);
        }
    }
}
