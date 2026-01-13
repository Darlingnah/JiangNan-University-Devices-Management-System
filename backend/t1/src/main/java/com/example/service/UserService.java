package com.example.service;

import com.example.Relationship;
import com.example.RelationshipRepository;
import com.example.User;
import com.example.UserRepository;
import com.example.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RelationshipRepository relationshipRepository;

    public LoginResponse login(LoginRequest request) {
        //System.out.println("name:"+request.getUsername());
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("用户名或密码错误"));

        // 简单密码验证，实际项目中应使用BCrypt等加密方式
        if (!user.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 简单token生成，实际项目中应使用JWT
        String token = generateSimpleToken(user.getUsername());

        return new LoginResponse(user.getId(), user.getUsername(), user.getRole(), token);
    }

    public UserDTO register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword()); // 实际项目中应加密
        // 使用用户选择的角色，如果没有选择则默认为STUDENT
        user.setRole(request.getRole() != null ? request.getRole() : User.Role.STUDENT);

        User savedUser = userRepository.save(user);
        return new UserDTO(savedUser);
    }

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserDTO::new)
                .collect(Collectors.toList());
    }

    public UploadUserResponse uploadUsers(UploadUserRequest request) {
        List<UploadUserRequest.User> users = request.getUsers();
        UploadUserResponse response = new UploadUserResponse();
        try {
            for(int i = 0; i < users.size(); i++) {
                UploadUserRequest.User user = users.get(i);
                Relationship relationship = new Relationship();
                relationship.setStuId(user.getStuId());
                relationship.setMajor(user.getMajor());
                relationship.setUsername(user.getName());
                relationship.setLeaderId(request.getId());
                if(!userRepository.existsByUsername(user.getStuId())){
                    User newUser = new User();
                    newUser.setUsername(user.getStuId());
                    newUser.setRole(user.getRole());
                    newUser.setPassword(user.getStuId());
                    newUser.setLeaderId(request.getId());
                    userRepository.save(newUser);
                }
                relationshipRepository.save(relationship);
            }
            response.setCode(1);
            response.setMessage("success");
            return response;
        }catch (RuntimeException e) {
            e.printStackTrace();
            response.setCode(0);
            response.setMessage(e.getMessage());
            return response;
        }
    }


    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return new UserDTO(user);
    }

    public List<Relationship> getSubUserById(Long id) {
        List<Relationship> users = relationshipRepository.findByLeaderId(id);
//        System.out.println(users);
        return users;
    }

    private String generateSimpleToken(String username) {
        // 简单token，实际项目中应使用JWT
        return "token_" + username + "_" + System.currentTimeMillis();
    }
}

