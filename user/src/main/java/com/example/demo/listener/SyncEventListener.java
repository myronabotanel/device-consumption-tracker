package com.example.demo.listener;

import com.example.demo.config.RabbitMQConfig;
import com.example.demo.entities.Person;
import com.example.demo.services.PersonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class SyncEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncEventListener.class);

    @Autowired
    private PersonService personService;

    // ✅ FIX: Adaugă containerFactory explicit!
    @RabbitListener(
            queues = RabbitMQConfig.USER_SYNC_QUEUE,
            containerFactory = "rabbitListenerContainerFactory"  // ← CRUCIAL!
    )
    public void handleSyncEvent(Map<String, Object> event) {
        try {
            LOGGER.info("📥 User-service received sync event: {}", event);

            String eventType = (String) event.get("eventType");
            LOGGER.info("📥 Event type: {}", eventType);

            if (eventType != null && eventType.startsWith("USER_")) {
                UUID userId = UUID.fromString((String) event.get("id"));

                switch (eventType) {
                    case "USER_ADDED":
                        handleUserAdded(event, userId);
                        break;

                    case "USER_UPDATED":
                        handleUserUpdated(event, userId);
                        break;

                    case "USER_DELETED":
                        if (personService.existsById(userId)) {
                            personService.deleteById(userId);
                            LOGGER.info("🗑️ User profile {} deleted via sync event", userId);
                        } else {
                            LOGGER.warn("⚠️ User profile {} not found for deletion", userId);
                        }
                        break;

                    default:
                        LOGGER.warn("⚠️ Unknown user event type: {}", eventType);
                }
            }
            else if (eventType != null && eventType.startsWith("DEVICE_")) {
                LOGGER.debug("ℹ️ Ignoring device event {} (User-service doesn't store devices)", eventType);
            }

        } catch (Exception e) {
            LOGGER.error("❌ Failed to process sync event: {}", event, e);
        }
    }

    private void handleUserAdded(Map<String, Object> event, UUID userId) {
        try {
            if (personService.existsById(userId)) {
                LOGGER.warn("⚠️ User profile {} already exists, skipping creation", userId);
                return;
            }

            String name = (String) event.get("name");
            String address = (String) event.get("address");
            Integer age = event.get("age") != null
                    ? ((Number) event.get("age")).intValue()
                    : null;

            if (name == null || address == null || age == null) {
                LOGGER.error("❌ Incomplete user data in USER_ADDED event for user {}", userId);
                return;
            }

            Person person = new Person();
            person.setId(userId);
            person.setName(name);
            person.setAddress(address);
            person.setAge(age);

            personService.save(person);
            LOGGER.info("✅ User profile {} created via USER_ADDED event", userId);

        } catch (Exception e) {
            LOGGER.error("❌ Failed to create user profile {}: {}", userId, e.getMessage(), e);
        }
    }

    private void handleUserUpdated(Map<String, Object> event, UUID userId) {
        try {
            var personOpt = personService.findById(userId);

            if (personOpt.isEmpty()) {
                LOGGER.warn("⚠️ User profile {} not found for update, creating it", userId);
                handleUserAdded(event, userId);
                return;
            }

            Person person = personOpt.get();

            if (event.containsKey("name")) {
                person.setName((String) event.get("name"));
            }
            if (event.containsKey("address")) {
                person.setAddress((String) event.get("address"));
            }
            if (event.containsKey("age")) {
                Integer age = event.get("age") != null
                        ? ((Number) event.get("age")).intValue()
                        : null;
                person.setAge(age);
            }

            personService.save(person);
            LOGGER.info("✅ User profile {} updated via USER_UPDATED event", userId);

        } catch (Exception e) {
            LOGGER.error("❌ Failed to update user profile {}: {}", userId, e.getMessage(), e);
        }
    }
}