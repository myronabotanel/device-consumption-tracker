package org.example.services;

import org.example.config.RabbitMQConfig;
import org.example.dtos.AdminUserDTO;
import org.example.dtos.RegisterDTO;
import org.example.dtos.DeviceDetailsDTO;
import org.example.entities.User;
import org.example.handlers.exceptions.ResourceNotFoundException;
import org.example.repositories.UserRepository;
import org.example.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RabbitTemplate rabbitTemplate;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Autowired
    public AuthService(UserRepository userRepository,
                       RabbitTemplate rabbitTemplate,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // ========== HELPER: trimite coada device si asteapta raspuns

    @SuppressWarnings("unchecked")
    private Map<String, Object> sendDeviceCommand(Map<String, Object> command) {
        try {
            LOGGER.info("📤 Sending device command: {}", command.get("action"));

            Object response = rabbitTemplate.convertSendAndReceive(
                    RabbitMQConfig.DEVICE_COMMAND_QUEUE,
                    command
            );

            if (response instanceof Map) {
                Map<String, Object> result = (Map<String, Object>) response;

                Boolean success = (Boolean) result.get("success");
                if (success != null && !success) {
                    String error = (String) result.get("error");
                    throw new RuntimeException("Device operation failed: " + error);
                }

                return result;
            }

            throw new RuntimeException("Invalid response from Device Service");

        } catch (Exception e) {
            LOGGER.error("❌ Device command failed: {}", e.getMessage());
            throw new RuntimeException("Device operation failed: " + e.getMessage());
        }
    }

    // ========== HELPER: trimite coada user si asteapta raspuns

    @SuppressWarnings("unchecked")
    private Map<String, Object> sendUserCommand(Map<String, Object> command) {
        try {
            LOGGER.info("📤 Sending user command: {}", command.get("action"));

            Object response = rabbitTemplate.convertSendAndReceive(
                    RabbitMQConfig.USER_COMMAND_QUEUE,
                    command
            );

            if (response instanceof Map) {
                Map<String, Object> result = (Map<String, Object>) response;

                Boolean success = (Boolean) result.get("success");
                if (success != null && !success) {
                    String error = (String) result.get("error");
                    throw new RuntimeException("User operation failed: " + error);
                }

                return result;
            }

            throw new RuntimeException("Invalid response from User Service");

        } catch (Exception e) {
            LOGGER.error("❌ User command failed: {}", e.getMessage());
            throw new RuntimeException("User operation failed: " + e.getMessage());
        }
    }

    // ========== USER SYNC EVENTS ==========

    private void publishUserSyncEvent(String eventType, User user) {
        Map<String, Object> syncMessage = Map.of(
                "eventType", eventType,
                "id", user.getId().toString(),
                "username", user.getUsername(),
                "role", user.getRole()
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_EXCHANGE, "", syncMessage);
        LOGGER.info("📢 Published {} event for user {}", eventType, user.getId());
    }

    private void publishUserAddedEvent(User user, RegisterDTO dto) {
        Map<String, Object> syncMessage = Map.of(
                "eventType", "USER_ADDED",
                "id", user.getId().toString(),
                "username", user.getUsername(),
                "role", user.getRole(),
                "name", dto.getName(),
                "address", dto.getAddress(),
                "age", dto.getAge()
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_EXCHANGE, "", syncMessage);
        LOGGER.info("📢 Published USER_ADDED event for {}", user.getId());
    }

    private void publishUserUpdatedEvent(UUID id, AdminUserDTO updateDTO) {
        User user = userRepository.findById(id).orElseThrow();
        Map<String, Object> syncMessage = new HashMap<>();
        syncMessage.put("eventType", "USER_UPDATED");
        syncMessage.put("id", user.getId().toString());
        syncMessage.put("username", user.getUsername());
        syncMessage.put("role", user.getRole());
        if (updateDTO.getName() != null) syncMessage.put("name", updateDTO.getName());
        if (updateDTO.getAddress() != null) syncMessage.put("address", updateDTO.getAddress());
        if (updateDTO.getAge() != null) syncMessage.put("age", updateDTO.getAge());
        rabbitTemplate.convertAndSend(RabbitMQConfig.SYNC_EXCHANGE, "", syncMessage);
        LOGGER.info("📢 Published USER_UPDATED event for {}", user.getId());
    }

    // ========== USER MANAGEMENT ==========

    /**
     * FIX: Aduce profilurile complete prin RabbitMQ (nu HTTP)
     */
    @SuppressWarnings("unchecked")
    public List<AdminUserDTO> getAllUsersAdmin() {
        try {
            // toti userii din auth-db
            List<User> authUsers = userRepository.findAll();

            // trimitem coada la user prin rabbitmq
            Map<String, Object> command = Map.of("action", "GET_ALL_PROFILES");
            Map<String, Object> response = sendUserCommand(command);

            // trimitem lista progiluri din raspuns
            Object profilesData = response.get("profiles");
            List<Map<String, Object>> profiles = new ArrayList<>();

            if (profilesData instanceof List) {
                profiles = (List<Map<String, Object>>) profilesData;
            }

            LOGGER.info("📥 Received {} profiles from user-service via RabbitMQ", profiles.size());

            //  (userId -> profile)
            Map<String, Map<String, Object>> profileMap = new HashMap<>();
            for (Map<String, Object> profile : profiles) {
                String userId = (String) profile.get("id");
                profileMap.put(userId, profile);
            }

            // auth + user-service
            List<AdminUserDTO> result = new ArrayList<>();
            for (User u : authUsers) {
                String userId = u.getId().toString();
                Map<String, Object> profile = profileMap.get(userId);

                AdminUserDTO dto = new AdminUserDTO(
                        u.getId(),
                        u.getUsername(),
                        u.getRole(),
                        u.getPassword(),
                        // Datele de profil din user-service (sau null dacă nu exista)
                        profile != null ? (String) profile.get("name") : null,
                        profile != null ? (String) profile.get("address") : null,
                        profile != null ? (Integer) profile.get("age") : null
                );

                result.add(dto);

                LOGGER.debug("✅ Merged user {}: username={}, name={}, age={}",
                        userId, u.getUsername(), dto.getName(), dto.getAge());
            }

            LOGGER.info("✅ Successfully merged {} users with profiles", result.size());
            return result;

        } catch (Exception e) {
            LOGGER.error("❌ Failed to fetch user profiles via RabbitMQ: {}", e.getMessage(), e);
            // Fallback: doar datele din auth
            List<AdminUserDTO> result = new ArrayList<>();
            for (User u : userRepository.findAll()) {
                result.add(new AdminUserDTO(
                        u.getId(), u.getUsername(), u.getRole(),
                        u.getPassword(), null, null, null
                ));
            }
            return result;
        }
    }

    public UUID register(RegisterDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("Username already exists!");
        }
        User authUser = new User();
        authUser.setUsername(dto.getUsername());
        authUser.setPassword(passwordEncoder.encode(dto.getPassword()));
        authUser.setRole(dto.getRole());
        authUser = userRepository.save(authUser);
        publishUserAddedEvent(authUser, dto);
        return authUser.getId();
    }

    public Map<String, String> loginAndReturnUser(String username, String password) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        String token = jwtService.generateToken(
                user.getId().toString(),
                user.getUsername(),
                user.getRole()
        );
        return Map.of("token", token, "id", user.getId().toString());
    }

    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found");
        }
        User user = userRepository.findById(id).orElseThrow();
        userRepository.deleteById(id);
        publishUserSyncEvent("USER_DELETED", user);
        LOGGER.info("User {} deleted", id);
    }

    public void updateUserProfile(UUID id, AdminUserDTO updateDTO) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found");
        }
        publishUserUpdatedEvent(id, updateDTO);
    }

    public UUID publicRegister(RegisterDTO dto) {
        long userCount = userRepository.count();
        dto.setRole(userCount == 0 ? "ADMIN" : "CLIENT");
        return register(dto);
    }

    // ========== DEVICE MANAGEMENT VIA RABBITMQ ==========

    @SuppressWarnings("unchecked")
    public List<DeviceDetailsDTO> getAllDevicesAdmin() {
        Map<String, Object> command = Map.of("action", "GET_ALL_DEVICES");
        Map<String, Object> response = sendDeviceCommand(command);

        List<DeviceDetailsDTO> devices = new ArrayList<>();
        Object devicesData = response.get("devices");

        if (devicesData instanceof List) {
            for (Object obj : (List<?>) devicesData) {
                if (obj instanceof Map) {
                    Map<String, Object> deviceMap = (Map<String, Object>) obj;
                    UUID id = UUID.fromString((String) deviceMap.get("id"));
                    String name = (String) deviceMap.get("name");
                    Float maxConsumption = deviceMap.get("maxConsumption") != null
                            ? ((Number) deviceMap.get("maxConsumption")).floatValue()
                            : null;
                    devices.add(new DeviceDetailsDTO(id, name, maxConsumption));
                }
            }
        }

        LOGGER.info("Retrieved {} devices via RabbitMQ", devices.size());
        return devices;
    }

    public UUID createDevice(DeviceDetailsDTO deviceDTO) {
        Map<String, Object> command = Map.of(
                "action", "CREATE_DEVICE",
                "name", deviceDTO.getName(),
                "maxConsumption", deviceDTO.getMaxConsumption()
        );

        Map<String, Object> response = sendDeviceCommand(command);
        String deviceId = (String) response.get("deviceId");

        UUID id = UUID.fromString(deviceId);
        LOGGER.info("Device created via RabbitMQ with id {}", id);
        return id;
    }

    public void updateDevice(UUID id, DeviceDetailsDTO deviceDTO) {
        Map<String, Object> command = Map.of(
                "action", "UPDATE_DEVICE",
                "deviceId", id.toString(),
                "name", deviceDTO.getName(),
                "maxConsumption", deviceDTO.getMaxConsumption()
        );

        sendDeviceCommand(command);
        LOGGER.info("Device {} updated via RabbitMQ", id);
    }

    public void deleteDevice(UUID id) {
        Map<String, Object> command = Map.of(
                "action", "DELETE_DEVICE",
                "deviceId", id.toString()
        );

        sendDeviceCommand(command);
        LOGGER.info("Device {} deleted via RabbitMQ", id);
    }

    public void assignDeviceToUser(UUID userId, UUID deviceId) {
        Map<String, Object> command = Map.of(
                "action", "ASSIGN_DEVICE",
                "userId", userId.toString(),
                "deviceId", deviceId.toString()
        );

        sendDeviceCommand(command);
        LOGGER.info("Device {} assigned to user {} via RabbitMQ", deviceId, userId);
    }

    public void unassignDeviceFromUser(UUID userId, UUID deviceId) {
        Map<String, Object> command = Map.of(
                "action", "UNASSIGN_DEVICE",
                "userId", userId.toString(),
                "deviceId", deviceId.toString()
        );

        sendDeviceCommand(command);
        LOGGER.info("Device {} unassigned from user {} via RabbitMQ", deviceId, userId);
    }

    @SuppressWarnings("unchecked")
    public List<?> getDevicesByUser(UUID userId) {
        Map<String, Object> command = Map.of(
                "action", "GET_USER_DEVICES",
                "userId", userId.toString()
        );

        Map<String, Object> response = sendDeviceCommand(command);
        Object devices = response.get("devices");

        return devices instanceof List ? (List<?>) devices : new ArrayList<>();
    }

    public List<?> getDevicesByUserWithAuth(UUID userId, String requesterRole, UUID requesterId) {
        if ("ADMIN".equalsIgnoreCase(requesterRole) || requesterId.equals(userId)) {
            return getDevicesByUser(userId);
        }
        throw new RuntimeException("Forbidden: insufficient permissions");
    }
}