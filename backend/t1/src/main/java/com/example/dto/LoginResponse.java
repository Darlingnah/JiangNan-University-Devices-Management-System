package com.example.dto;

import com.example.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private Long id;
    private String username;
    private User.Role role;
    private String token; // 简单起见，这里可以返回用户名作为token，实际项目中应使用JWT
}

