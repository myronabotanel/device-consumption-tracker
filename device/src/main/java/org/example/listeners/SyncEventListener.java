package org.example.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.config.RabbitMQConfig;
import org.example.entities.User;
import org.example.repositories.UserRepository;
import org.example.services.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 🔄 LISTENER pentru evenimente de sincronizare în DEVICE SERVICE
 *
 * Ascultă coada device.sync.queue (legată la synchronization.fanout exchange)
 *
 * Procesează:
 * 1️⃣ USER_ADDED - Creează user în tabela locală (pentru referință FK)
 * 2️⃣ USER_UPDATED - Actualizează user în tabela locală
 * 3️⃣ USER_DELETED - Șterge toate asignările device-urilor acelui user
 * 4️⃣ DEVICE_CREATED/UPDATED - Nu procesează (Device service e sursa)
 * 5️⃣ DEVICE_DELETED - Nu procesează (Device service e sursa)
 */
@Component
public class SyncEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncEventListener.class);

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public SyncEventListener() {
        LOGGER.info("🚀 DEVICE SERVICE SyncEventListener INITIALIZED");
    }

    /**
     * ✅ FIX: Parametrul trebuie să fie Map<String, Object>, NU String!
     * Jackson2JsonMessageConverter va deserializa automat JSON → Map
     */
    @RabbitListener(queues = RabbitMQConfig.DEVICE_SYNC_QUEUE)
    public void handleSyncEvent(Map<String, Object> event) {
        try {
            LOGGER.info("📥 Device-service received event: {}", event);

            String eventType = (String) event.get("eventType");
            LOGGER.info("📥 Event type: {}", eventType);

            // ========== PROCESARE EVENIMENTE USER ==========
            if (eventType != null && eventType.startsWith("USER_")) {
                handleUserEvent(eventType, event);
            }
            // ========== PROCESARE EVENIMENTE DEVICE ==========
            else if (eventType != null && eventType.startsWith("DEVICE_")) {
                LOGGER.debug("ℹ️ Ignoring device event {} (Device-service is the source)", eventType);
            }

        } catch (Exception e) {
            LOGGER.error("❌ Failed to process sync event: {}", event, e);
        }
    }

    /**
     * 👤 Procesare evenimente USER
     */
    private void handleUserEvent(String eventType, Map<String, Object> event) {
        try {
            UUID userId = UUID.fromString((String) event.get("id"));
            String username = (String) event.get("username");
            String role = (String) event.get("role");

            LOGGER.info("🔍 Processing {} for user: id={}, username={}, role={}",
                    eventType, userId, username, role);

            switch (eventType) {
                case "USER_ADDED":
                    // Verificăm dacă user-ul există deja
                    Optional<User> existing = userRepository.findById(userId);
                    if (existing.isEmpty()) {
                        User newUser = new User();
                        newUser.setId(userId);
                        newUser.setUsername(username);
                        newUser.setRole(role);
                        userRepository.save(newUser);
                        LOGGER.info("✅ User {} (username: {}) synced to Device-service DB",
                                userId, username);
                    } else {
                        LOGGER.warn("⚠️ User {} already exists in Device-service, skipping insert", userId);
                    }
                    break;

                case "USER_UPDATED":
                    // Actualizăm user-ul în tabela locală
                    Optional<User> userToUpdate = userRepository.findById(userId);
                    if (userToUpdate.isPresent()) {
                        User user = userToUpdate.get();
                        user.setUsername(username);
                        user.setRole(role);
                        userRepository.save(user);
                        LOGGER.info("🔄 User {} updated in Device-service DB", userId);
                    } else {
                        LOGGER.warn("⚠️ User {} not found for update, creating new entry", userId);
                        User newUser = new User();
                        newUser.setId(userId);
                        newUser.setUsername(username);
                        newUser.setRole(role);
                        userRepository.save(newUser);
                    }
                    break;

                case "USER_DELETED":
                    // Dezasignăm toate device-urile user-ului (setăm userId = null)
                    LOGGER.info("🗑️ Unassigning all devices for user {}", userId);
                    deviceService.deleteAllDevicesForUser(userId);

                    // Ștergem user-ul din tabela locală
                    userRepository.deleteById(userId);
                    LOGGER.info("✅ User {} deleted from Device-service DB", userId);
                    break;

                default:
                    LOGGER.warn("⚠️ Unknown user event type: {}", eventType);
            }

        } catch (Exception e) {
            LOGGER.error("❌ Error processing user event", e);
            LOGGER.error("Event details: {}", event);
        }
    }
}