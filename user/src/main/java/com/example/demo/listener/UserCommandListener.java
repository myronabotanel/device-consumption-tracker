package com.example.demo.listener;

import com.example.demo.config.RabbitMQConfig;
import com.example.demo.entities.Person;
import com.example.demo.services.PersonService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
public class UserCommandListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserCommandListener.class);

    @Autowired
    private PersonService personService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * ✅ Ascultă comenzi de la Auth Service și returnează răspunsul automat
     */
    @RabbitListener(queues = RabbitMQConfig.USER_COMMAND_QUEUE)
    @SendTo  // Returnează automat răspunsul în reply-to queue
    public Map<String, Object> handleUserCommand(@Payload Map<String, Object> command) {
        try {
            LOGGER.info("📥 User-service received command: {}", command);

            String action = (String) command.get("action");
            LOGGER.info("📥 Processing action: {}", action);

            switch (action) {
                case "GET_ALL_PROFILES":
                    return handleGetAllProfiles();

                default:
                    LOGGER.warn("⚠️ Unknown action: {}", action);
                    return Map.of(
                            "success", false,
                            "error", "Unknown action: " + action
                    );
            }

        } catch (Exception e) {
            LOGGER.error("❌ Failed to process user command", e);
            return Map.of(
                    "success", false,
                    "error", e.getMessage()
            );
        }
    }

    /**
     * 📋 Returnează toate profilurile (id, name, address, age)
     */
    private Map<String, Object> handleGetAllProfiles() {
        List<Person> persons = personService.findAllPersonEntities();

        List<Map<String, Object>> profilesList = persons.stream()
                .map(person -> {
                    Map<String, Object> profileMap = new HashMap<>();
                    profileMap.put("id", person.getId().toString());
                    profileMap.put("name", person.getName());
                    profileMap.put("address", person.getAddress());
                    profileMap.put("age", person.getAge());
                    return profileMap;
                })
                .collect(Collectors.toList());

        LOGGER.info("✅ Returning {} profiles via RabbitMQ", profilesList.size());
        return Map.of(
                "success", true,
                "profiles", profilesList
        );
    }
}