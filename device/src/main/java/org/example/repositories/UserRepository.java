package org.example.repositories;

import org.example.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * 🗄️ Repository pentru User în DEVICE SERVICE
 *
 * IMPORTANT:
 * - Acesta NU este același tabel ca în AUTH SERVICE
 * - Este o REPLICĂ locală (sincronizată prin RabbitMQ)
 * - Folosit pentru referință FK în Device (userId)
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    // Metode standard: findById, save, delete, findAll
}