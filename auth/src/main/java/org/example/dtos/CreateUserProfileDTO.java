package org.example.dtos;

import java.util.UUID;

public class CreateUserProfileDTO
{
    private UUID authUserId;
    
    private String name;
    
    private String address;
    
    private Integer age;

    public CreateUserProfileDTO() {}

    public CreateUserProfileDTO(UUID authUserId, String name, String address, Integer age) {
        this.authUserId = authUserId;
        this.name = name;
        this.address = address;
        this.age = age;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public void setAuthUserId(UUID authUserId) {
        this.authUserId = authUserId;
    }

    public UUID getAuthUserId() {
        return authUserId;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public Integer getAge() {
        return age;
    }
}
