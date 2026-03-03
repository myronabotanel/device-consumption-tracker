package org.example.dtos;

import org.example.dtos.validators.annotation.*;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;
import java.util.UUID;

public class DeviceDetailsDTO {
    private UUID id;
    
    @NotBlank(message = "name is required")
    private String name;
    
    @ConsumptionLimit(value = 1000f, message = "max consumption must be <= 1000")
    protected Float maxConsumption;

    public DeviceDetailsDTO() {}

    public DeviceDetailsDTO(UUID id, String name, Float maxConsumption) {
        this.id = id;
        this.name = name;
        this.maxConsumption = maxConsumption;
    }

    public DeviceDetailsDTO(String name, Float maxConsumption) {
        this.name = name;
        this.maxConsumption = maxConsumption;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setMaxConsumption(Float maxConsumption) {
        this.maxConsumption = maxConsumption;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Float getMaxConsumption() {
        return maxConsumption;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeviceDetailsDTO that = (DeviceDetailsDTO) o;
        return Objects.equals(name, that.name) &&
                Objects.equals(maxConsumption, that.maxConsumption);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, maxConsumption);
    }
}
