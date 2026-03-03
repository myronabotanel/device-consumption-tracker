package org.example.dtos;
import java.util.Objects;
import java.util.UUID;

public class DeviceDTO
{
    private UUID id;
    
    private String name;
    
    private Float maxConsumption;

    public DeviceDTO() {}

    public DeviceDTO(UUID id, String name, Float maxConsumption) {
        this.id = id;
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

    @Override public boolean equals (Object o){
        if(this == o) return true;
        if(o == null || getClass() != o.getClass()) return false;
        DeviceDTO that = (DeviceDTO) o;
        return maxConsumption == that.maxConsumption && Objects.equals(name, that.name);
    }
    @Override public int hashCode() {return Objects.hash(name, maxConsumption);}
}
