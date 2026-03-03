package org.example.dtos;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class DeviceDetailsDTO {
    private UUID id;
    
    @NotBlank(message = "name is required")
    private String name;
    
    private Float maxConsumption;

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

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Float getMaxConsumption() {
        return maxConsumption;
    }

    public void setMaxConsumption(Float maxConsumption) {
        this.maxConsumption = maxConsumption;
    }
}




