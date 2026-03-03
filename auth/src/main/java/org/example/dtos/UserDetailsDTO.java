package org.example.dtos;

import jakarta.validation.constraints.NotBlank;
import org.example.dtos.validators.annotation.ValidPassword;

import java.util.UUID;

public class UserDetailsDTO
{
    private UUID id;

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    @ValidPassword
    private String password;

    private String role;

    public UserDetailsDTO() {}

    public UserDetailsDTO(UUID id, String username, String password, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }
}
