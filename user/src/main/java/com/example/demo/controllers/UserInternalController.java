package com.example.demo.controllers;

import com.example.demo.dtos.CreateUserProfileDTO;
import com.example.demo.entities.Person;
import com.example.demo.repositories.PersonRepository;
import com.example.demo.services.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * controller accesibil doar intre auth-service & user-service.
 */
@RestController
@RequestMapping("/internal/users")
@Tag(name = "Internal Users", description = "Internal endpoints for inter-service communication. Used by auth-service.")
public class UserInternalController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserInternalController.class);
    private final PersonService personService;

    public UserInternalController(PersonService personService) {
        this.personService = personService;
    }

    @Operation(
            summary = "Create user profile (internal)",
            description = "Internal endpoint: Creates a user profile synchronized with auth-service. Used during user registration."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User profile created successfully",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<Void> createUserProfile(@RequestBody CreateUserProfileDTO dto) {
        try {
            LOGGER.info("🔄 Received request to create profile for auth user {}", dto.getAuthUserId());

            Person person = new Person();
            person.setId(dto.getAuthUserId()); // UUID sincronizat cu auth-db
            person.setName(dto.getName());
            person.setAddress(dto.getAddress());
            person.setAge(dto.getAge());
            
            LOGGER.debug("📝 Creating person entity: name={}, address={}, age={}", 
                    dto.getName(), dto.getAddress(), dto.getAge());
            
            personService.save(person);

            LOGGER.info("✅ User profile created successfully for {}", dto.getName());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            LOGGER.error("❌ Failed to create user profile for {}: {} - {}", 
                    dto.getAuthUserId(), e.getClass().getName(), e.getMessage(), e);
            throw e;  // Let Spring handle the error response
        }
    }

    @Operation(
            summary = "Delete user profile (internal)",
            description = "Internal endpoint: Deletes a user profile. Used by auth-service during user deletion."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User profile deleted successfully",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "User profile not found",
                    content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserProfile(@PathVariable UUID id) {
        try {
            LOGGER.info("🔄 Deleting user profile for {}", id);
            if (!personService.existsById(id)) {
                LOGGER.warn("⚠️ Profile not found for user {}", id);
                return ResponseEntity.notFound().build();
            }
            personService.deleteById(id);
            LOGGER.info("✅ Profile deleted for user {}", id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            LOGGER.error("❌ Failed to delete user profile for {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }
    @Operation(
            summary = "Get all profiles (internal)",
            description = "Internal endpoint: Retrieves all user profiles. Used by auth-service to aggregate user data."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of profiles retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Person.class)))
    })
    @GetMapping
    public ResponseEntity<List<Person>> getAllProfiles() {
        var profiles = personService.findAllPersonEntities();
        LOGGER.info("📤 Returning {} user profiles from user-service", profiles.size());
        return ResponseEntity.ok(profiles);
    }
    @Operation(
            summary = "Update user profile (internal)",
            description = "Internal endpoint: Updates user profile information (name, address, age). Used by auth-service during profile updates."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User profile updated successfully",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "User profile not found",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateUserProfile(
            @PathVariable UUID id,
            @RequestBody Map<String, Object> updates) {
        try {
            LOGGER.info("🔄 Updating user profile for {}", id);
            
            Optional<Person> personOpt = personService.findById(id);
            if (personOpt.isEmpty()) {
                LOGGER.warn("⚠️ Profile not found for user {}", id);
                return ResponseEntity.notFound().build();
            }

            Person person = personOpt.get();

            // Update doar campuri trimise.
            if (updates.containsKey("name")) {
                person.setName((String) updates.get("name"));
            }
            if (updates.containsKey("address")) {
                person.setAddress((String) updates.get("address"));
            }
            if (updates.containsKey("age")) {
                person.setAge((Integer) updates.get("age"));
            }
            personService.save(person);
            LOGGER.info("✅ Profile updated for user {}", id);

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            LOGGER.error("❌ Failed to update user profile for {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }
}
