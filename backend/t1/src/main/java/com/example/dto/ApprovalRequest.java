package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApprovalRequest {
    int result;
    String username;//审批人姓名
    String role;//身份
    String remark;//备注
    Long id;//预约单id
}
