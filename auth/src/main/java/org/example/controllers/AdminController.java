package org.example.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.dtos.RegisterDTO;
import org.example.dtos.AdminUserDTO;
import org.example.dtos.DeviceDetailsDTO;
import org.example.services.AuthService;
import org.example.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * AdminController - Controller pentru operațiuni admin (gestionare utilizatori + devices, dar,
 * la devices se va face evrificare dupa token in device-service)
 *
 */
@RestController
@RequestMapping("/admin")  // Toate endpoint-urile au prefix-ul /admin
@Tag(name = "Admin", description = "Admin endpoints for user management. Requires ADMIN role.")  // Tag pentru Swagger
@SecurityRequirement(name = "bearerAuth")  // Swagger: toate endpoint-urile necesita JWT token
public class AdminController {


    private static final Logger LOGGER = LoggerFactory.getLogger(AdminController.class);

    private final AuthService authService;
    private final JwtService jwtService;

    public AdminController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @Operation(
            summary = "Get all users",
            description = "Retrieves a list of all users with their profiles aggregated from auth-service and user-service. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of users retrieved successfully",
                    content = @Content(schema = @Schema(implementation = AdminUserDTO.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid JWT token",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role",
                    content = @Content)
    })
    @GetMapping("/users")
    public ResponseEntity<List<AdminUserDTO>> getAllUsers() {
        var users = authService.getAllUsersAdmin();  // Merge profile din ambele servicii
        return ResponseEntity.ok(users);
    }

    @Operation(
            summary = "Create a new user",
            description = "Creates a new user account. Default role is CLIENT if not specified. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role",
                    content = @Content),
            @ApiResponse(responseCode = "409", description = "Username already exists",
                    content = @Content)
    })
    @PostMapping("/users")
    public ResponseEntity<Void> createUser(@RequestBody RegisterDTO dto) {
        // Validare: doar admin poate crea useri
        if (dto.getRole() == null || dto.getRole().isEmpty()) {
            dto.setRole("CLIENT");  // Default role
        }

        try {
            LOGGER.info("🔄 Admin creating user: {} with role {}", dto.getUsername(), dto.getRole());
            UUID id = authService.register(dto);  //folosim prima metoda creata register
            LOGGER.info("✅ Admin created user {} with role {} and id {}", dto.getUsername(), dto.getRole(), id);
            return ResponseEntity.created(URI.create("/admin/users/" + id)).build();
        } catch (Exception e) {
            LOGGER.error("❌ Failed to create user {}: {}", dto.getUsername(), e.getMessage(), e);
            throw e;  // Re-throw so Spring handles the error response
        }
    }
    @Operation(
            summary = "Update user profile",
            description = "Updates user profile information (name, address, age). Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated successfully",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role",
                    content = @Content)
    })
    @PutMapping("/users/{id}")
    public ResponseEntity<Void> updateUser(
            @PathVariable UUID id,
            @RequestBody AdminUserDTO updateDTO) {

        authService.updateUserProfile(id, updateDTO);
        LOGGER.info("Admin updated user {}", id);

        return ResponseEntity.ok().build();
    }


    @Operation(
            summary = "Delete user",
            description = "Deletes a user and all associated data (auth, profile, device mappings). Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted successfully",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role",
                    content = @Content)
    })
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        try {
            LOGGER.info("🔄 Admin deleting user {}", id);
            authService.deleteUser(id);
            LOGGER.info("✅ Admin deleted user {}", id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            LOGGER.error("❌ Failed to delete user {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    // ========== DEVICE MANAGEMENT ENDPOINTS ==========

    @Operation(
            summary = "Get all devices",
            description = "Retrieves a list of all devices from device-service. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of devices retrieved successfully",
                    content = @Content(schema = @Schema(implementation = DeviceDetailsDTO.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid JWT token",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role",
                    content = @Content)
    })
    @GetMapping("/devices")
    public ResponseEntity<List<DeviceDetailsDTO>> getAllDevices() {
        var devices = authService.getAllDevicesAdmin();
        return ResponseEntity.ok(devices);
    }

    @Operation(
            summary = "Create a new device",
            description = "Creates a new device in device-service. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Device created successfully",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role",
                    content = @Content)
    })
    @PostMapping("/devices")
    public ResponseEntity<Void> createDevice(@RequestBody DeviceDetailsDTO deviceDTO) {
        UUID id = authService.createDevice(deviceDTO);
        LOGGER.info("Admin created device {} with id {}", deviceDTO.getName(), id);

        return ResponseEntity.created(URI.create("/admin/devices/" + id)).build();
    }

    @Operation(
            summary = "Update device",
            description = "Updates device information (name, maxConsumption) in device-service. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Device updated successfully",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Device not found",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role",
                    content = @Content)
    })
    @PutMapping("/devices/{id}")
    public ResponseEntity<Void> updateDevice(
            @PathVariable UUID id,
            @RequestBody DeviceDetailsDTO deviceDTO) {

        authService.updateDevice(id, deviceDTO);
        LOGGER.info("Admin updated device {}", id);

        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Delete device",
            description = "Deletes a device and all associated user-device mappings from device-service. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Device deleted successfully",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Device not found",
                    content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role",
                    content = @Content)
    })
    @DeleteMapping("/devices/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
        authService.deleteDevice(id);
        LOGGER.info("Admin deleted device {}", id);

        return ResponseEntity.noContent().build();
    }

    // ========== USER-DEVICE MANAGEMENT ENDPOINTS ==========

    @Operation(
            summary = "Assign device to user",
            description = "Assigns a device to a user. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Device assigned successfully",
                    content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role",
                    content = @Content)
    })
    @PostMapping("/user-device/{userId}/{deviceId}")
    public ResponseEntity<String> assignDeviceToUser(
            @PathVariable UUID userId,
            @PathVariable UUID deviceId) {
        authService.assignDeviceToUser(userId, deviceId);
        LOGGER.info("Admin assigned device {} to user {}", deviceId, userId);
        return ResponseEntity.ok("Device assigned successfully");
    }

    @Operation(
            summary = "Unassign device from user",
            description = "Unassigns a device from a user. Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Device unassigned successfully",
                    content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden - requires ADMIN role",
                    content = @Content)
    })
    @DeleteMapping("/user-device/{userId}/{deviceId}")
    public ResponseEntity<Void> unassignDeviceFromUser(
            @PathVariable UUID userId,
            @PathVariable UUID deviceId) {
        authService.unassignDeviceFromUser(userId, deviceId);
        LOGGER.info("Admin unassigned device {} from user {}", deviceId, userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Get devices for user",
            description = "Retrieves all devices assigned to a user. ADMIN can see any user's devices, CLIENT can only see their own."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of user devices retrieved successfully",
                    content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions",
                    content = @Content)
    })
    @GetMapping("/user-device/{userId}")
    public ResponseEntity<List<?>> getDevicesByUser(
            @PathVariable UUID userId,
            @RequestHeader("Authorization") String authHeader) {

        // Extragem token-ul și informațiile despre user
        String token = authHeader.replace("Bearer ", "");
        String role = jwtService.extractRole(token);
        UUID requesterId = UUID.fromString(jwtService.extractUserId(token));

        var devices = authService.getDevicesByUserWithAuth(userId, role, requesterId);
        return ResponseEntity.ok(devices);
    }
}