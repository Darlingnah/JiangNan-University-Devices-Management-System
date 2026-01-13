package com.example.dto;

import com.example.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetFormRequest {
    Integer id;//申请人id
    int userId;//当前用户id
    User.Role role;//当前用户角色
}
