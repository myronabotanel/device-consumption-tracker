package org.example.dtos.builders;

import org.example.dtos.UserDTO;
import org.example.dtos.UserDetailsDTO;
import org.example.entities.User;

public class UserBuilder
{
    public static UserDTO toUserDTO(User user) {
        return new UserDTO(user.getId(), user.getUsername(), user.getRole());
    }

    public static UserDetailsDTO toUserDetailsDTO(User user) {
        return new UserDetailsDTO(user.getId(), user.getUsername(), null, user.getRole());
    }

    public static User toEntity(UserDetailsDTO dto) {
        return new User(dto.getUsername(), dto.getPassword(), dto.getRole());
    }
}
