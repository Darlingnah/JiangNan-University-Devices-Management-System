package com.example.dto;

import com.example.User;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private User.Role role;

    public UserDTO(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.role = user.getRole();
    }
}

