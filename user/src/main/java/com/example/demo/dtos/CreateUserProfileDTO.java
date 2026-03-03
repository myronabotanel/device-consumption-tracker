package com.example.demo.dtos;

import java.util.UUID;


public class CreateUserProfileDTO {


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

    public UUID getAuthUserId() { return authUserId; }
    public void setAuthUserId(UUID authUserId) { this.authUserId = authUserId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
}