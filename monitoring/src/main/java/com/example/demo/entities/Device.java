package com.example.demo.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name = "devices")
public class Device {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;  // Nu generăm ID - vine din sincronizare

    @Column(name = "name")
    private String name;

    @Column(name = "max_consumption")
    private Float maxConsumption;

    public Device() {}

    public Device(UUID id, String name, Float maxConsumption) {
        this.id = id;
        this.name = name;
        this.maxConsumption = maxConsumption;
    }

    // Getters & Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Float getMaxConsumption() { return maxConsumption; }
    public void setMaxConsumption(Float maxConsumption) { this.maxConsumption = maxConsumption; }
}