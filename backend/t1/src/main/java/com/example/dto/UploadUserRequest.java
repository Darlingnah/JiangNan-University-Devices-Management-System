package com.example.dto;

import com.example.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadUserRequest {
    private int id;
    private List<User> users;
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class User {
        private String name;
        private String stuId;
        private String major;
        private com.example.User.Role role;
    };
}
