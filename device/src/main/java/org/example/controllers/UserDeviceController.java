package org.example.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.entities.Device;
import org.example.services.DeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import static org.hibernate.sql.ast.SqlTreeCreationLogger.LOGGER;

@RestController
@RequestMapping("/user-device")
@Tag(name = "User-Device Associations", description = "Endpoints for managing device assignments to users")
public class UserDeviceController {

    private final DeviceService deviceService;

    public UserDeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @Operation(
            summary = "Assign device to user (internal)",
            description = "Internal endpoint: Creates an association between a user and a device. Called by auth-service."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Device assigned successfully",
                    content = @Content)
    })
    @PostMapping("/{userId}/{deviceId}")
    public ResponseEntity<String> assignDevice(
            @PathVariable UUID userId,
            @PathVariable UUID deviceId) {
        deviceService.assignDeviceToUser(deviceId, userId);
        return ResponseEntity.ok("Device assigned successfully");
    }

    @Operation(
            summary = "Unassign device from user (internal)",
            description = "Internal endpoint: Removes the association between a user and a device. Called by auth-service."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Device unassigned successfully",
                    content = @Content)
    })
    @DeleteMapping("/{userId}/{deviceId}")
    public ResponseEntity<Void> unassignDevice(
            @PathVariable UUID userId,
            @PathVariable UUID deviceId) {
        deviceService.unassignDevice(deviceId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Get devices for user (internal)",
            description = "Internal endpoint: Retrieves all devices assigned to a user. Called by auth-service."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of user devices retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Device.class)))
    })
    @GetMapping("/{userId}")
    public ResponseEntity<List<Device>> getDevicesByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(deviceService.getDevicesByUser(userId));
    }
    
    @Operation(
            summary = "Delete all devices for user",
            description = "Internal endpoint: Unassigns all devices for a user. Used by auth-service during user deletion."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "All device assignments removed successfully",
                    content = @Content)
    })
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> deleteAllDevicesForUser(@PathVariable UUID userId) {
        deviceService.deleteAllDevicesForUser(userId);
        return ResponseEntity.noContent().build();
    }
}
