package com.example.dto;

import com.example.User;
import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    private User.Role role; // 用户选择的角色
}

