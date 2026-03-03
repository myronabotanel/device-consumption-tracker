package org.example.dtos;

import java.util.UUID;

public class AdminUserDTO {

    private UUID id;
    
    private String username;
    
    private String role;
    
    private String password;
    
    private String name;
    
    private String address;
    
    private Integer age;

    public AdminUserDTO() {}

    public AdminUserDTO(UUID id,
                        String username,
                        String role,
                        String password,
                        String name,
                        String address,
                        Integer age) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.password = password;
        this.name = name;
        this.address = address;
        this.age = age;
    }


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

    public String getPassword() {
        return password;
    }

    public void setPassword(String passwordHash) {
        this.password = passwordHash;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }
}









