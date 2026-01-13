package com.example.controller;

import com.example.Relationship;
import com.example.dto.*;
import com.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*") // 允许跨域访问
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = userService.login(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(@RequestBody RegisterRequest request) {
        System.out.println("register");
        try {
            UserDTO user = userService.register(request);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/uploadUsers")
    public UploadUserResponse uploadUsers(@RequestBody UploadUserRequest request) {
        UploadUserResponse uploadUserResponse = new UploadUserResponse();
        try {
            uploadUserResponse = userService.uploadUsers(request);
            return uploadUserResponse;
        } catch (RuntimeException e) {
            e.printStackTrace();
            uploadUserResponse.setCode(0);
            uploadUserResponse.setMessage(e.getMessage());
            return uploadUserResponse;
        }
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        try {
            UserDTO user = userService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/SubUser/{id}")
    public List<Relationship> getSubUserById(@PathVariable Long id) {
        try {
            return userService.getSubUserById(id);
        } catch (RuntimeException e) {
            return null;
        }
    }
}

