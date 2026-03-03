package org.example.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.dtos.DeviceDTO;
import org.example.dtos.DeviceDetailsDTO;
import org.example.dtos.builders.DeviceBuilder;
import org.example.entities.Device;
import org.example.repositories.DeviceRepository;
import org.example.services.DeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/devices")
@Validated
@CrossOrigin(origins = {"http://localhost", "http://localhost:80"}, allowCredentials = "true")
@Tag(name = "Devices", description = "Endpoints for device management")
public class DeviceController
{
    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @Operation(
            summary = "Get all devices",
            description = "Retrieves a list of all devices. Public endpoint, no authentication required."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of devices retrieved successfully",
                    content = @Content(schema = @Schema(implementation = DeviceDTO.class)))
    })
    @GetMapping
    public ResponseEntity<List<DeviceDTO>> getDevices() {
        return ResponseEntity.ok(deviceService.findAll());
    }
    @Operation(
            summary = "Get device by ID",
            description = "Retrieves detailed information about a specific device by its UUID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Device found",
                    content = @Content(schema = @Schema(implementation = DeviceDetailsDTO.class))),
            @ApiResponse(responseCode = "404", description = "Device not found",
                    content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<DeviceDetailsDTO> getDevice(@PathVariable UUID id) {
        return ResponseEntity.ok(deviceService.findDeviceById(id));
    }

    @Operation(
            summary = "Create a new device (internal)",
            description = "Internal endpoint: Creates a new device. Called by auth-service."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Device created successfully",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<Void> createDevice(@Valid @RequestBody DeviceDetailsDTO deviceDTO) {
        UUID id =  deviceService.insertDevice(deviceDTO);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).build();
    }

    @Operation(
            summary = "Update device (internal)",
            description = "Internal endpoint: Updates device information. Called by auth-service."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Device updated successfully",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Device not found",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateDevice(@PathVariable UUID id, @Valid @RequestBody DeviceDetailsDTO deviceDTO) {
        deviceService.updateDevice(id, deviceDTO);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Delete device (internal)",
            description = "Internal endpoint: Deletes a device and all associated user-device mappings. Called by auth-service."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Device deleted successfully",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Device not found",
                    content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
        deviceService.deleteDeviceById(id);
        return ResponseEntity.noContent().build();
    }
}
