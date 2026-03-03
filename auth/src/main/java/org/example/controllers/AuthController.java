package org.example.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.dtos.RegisterDTO;
import org.example.dtos.UserDetailsDTO;
import org.example.services.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@Validated
@Tag(name = "Authentication", description = "Endpoints for user registration and login")  // Tag pentru Swagger documentation
public class AuthController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    @Operation(
            summary = "Register a new user",
            description = "Creates a new user account. First user becomes ADMIN, subsequent users are CLIENT by default."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content),
            @ApiResponse(responseCode = "409", description = "Username already exists",
                    content = @Content)
    })
    @PostMapping("/register")  // HTTP POST la /auth/register
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        var id = authService.publicRegister(registerDTO);
        
        // Construim Location header pentru HTTP 201 Created
        URI location = URI.create("/auth/" + id);
        
        LOGGER.info("New user registered with id {}", id);
        
        // Returne HTTP 201 Created cu Location header
        return ResponseEntity.created(location).build();
    }

    @Operation(
            summary = "User login",
            description = "Authenticates a user and returns a JWT token for subsequent requests."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful",
                    content = @Content(schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials",
                    content = @Content)
    })
    @PostMapping("/login")  // HTTP POST la /auth/login
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        // Extragem username și password din request body
        String username = credentials.get("username");
        String password = credentials.get("password");

        var result = authService.loginAndReturnUser(username, password);

        LOGGER.info("User {} logged in", username);

        //frontend ul stocheaza token ul si l trimite in requesturi ulterioare.
        return ResponseEntity.ok(Map.of(
                "message", "Login successful",
                "username", username,
                "token", result.get("token"),
                "id", result.get("id")
        ));
    }

}
