package org.example.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * 📋 Entitatea User în DEVICE SERVICE
 *
 * IMPORTANT:
 * - Aceasta este o REPLICĂ locală a user-ilor din AUTH SERVICE
 * - Păstrează DOAR userId, username, role (NU parolă!)
 * - Folosită pentru referință FK în Device (userId)
 * - Se sincronizează prin RabbitMQ (USER_ADDED, USER_UPDATED, USER_DELETED)
 *
 * PATTERN: "Database per Service" + "Event-Driven Synchronization"
 * - Fiecare microserviciu are propria bază de date
 * - Sincronizarea se face prin evenimente (nu JOIN-uri între DB-uri)
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;  // ACELAȘI UUID ca în auth-db

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "role", nullable = false)
    private String role;  // ADMIN sau CLIENT

    // Constructori
    public User() {}

    public User(UUID id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    // Getters & Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}