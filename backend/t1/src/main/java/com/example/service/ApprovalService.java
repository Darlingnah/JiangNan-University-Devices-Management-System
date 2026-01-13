package com.example.service;

import com.example.AppointmentForm;
import com.example.AppointmentRepository;
import com.example.User;
import com.example.UserRepository;
import com.example.dto.AppointmentFromResponse;
import com.example.dto.ApprovalRequest;
import com.example.dto.ApprovalResponse;
import com.example.dto.GetFormRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Service
public class ApprovalService {

    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private UserRepository userRepository;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor  // 如果需要无参构造
    public static class QueryCondition {
        private User.Role role;
        private Integer progress;
    }

    //预约创建，progress = 1，每审批完一个+1;0为审批完成，-1为被退回
    public List<AppointmentForm> getForm(GetFormRequest request) {
        if(request.getRole() == User.Role.ADMIN)
        {
            List<QueryCondition> conditions = Arrays.asList(
                    new QueryCondition(User.Role.EXTERNAL, 1),
                    new QueryCondition(User.Role.TEACHER, 1),
                    new QueryCondition(User.Role.STUDENT, 2)
            );

            // 并行查询（提高性能）
            return conditions.stream()
                    .flatMap(condition ->
                            appointmentRepository.getFormsByTypeAndProgress(
                                    condition.getRole(),
                                    condition.getProgress()
                            ).stream()
                    )
                    .collect(Collectors.toList());
        }
        else if(request.getRole() == User.Role.TEACHER)
        {
            return appointmentRepository.getFormsByTypeAndProgress(User.Role.STUDENT,1);
        }
        else if(request.getRole() == User.Role.LEADER)
        {
            return appointmentRepository.getFormsByTypeAndProgress(User.Role.EXTERNAL,2);
        }
        else return null;
    }


    public ApprovalResponse changeFormStatu(ApprovalRequest approvalRequest)
    {
        try {
            AppointmentForm appointmentForm = appointmentRepository.findById(approvalRequest.getId()).orElse(null);
            if (appointmentForm == null) {
                return new ApprovalResponse(0, "预约单不存在！");
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date now = new Date();
            String date = sdf.format(now);
            //User user = userRepository.findById(approvalRequest.getUserId()).orElse(null);
            if (approvalRequest.getResult() == 1) {
                appointmentForm.setProgress(appointmentForm.getProgress() + 1);
                appointmentForm.setRemarks(appointmentForm.getRemarks() + "审批时间：" + date + "," + approvalRequest.getRole() + approvalRequest.getUsername() + "已审批通过。" + "\n");
            }
            if (approvalRequest.getResult() == 0) {
                appointmentForm.setProgress(-1);
                appointmentForm.setRemarks(appointmentForm.getRemarks() + "审批时间：" + date + "," + approvalRequest.getRole() + approvalRequest.getUsername() + "审批未通过，备注信息为：" + approvalRequest.getRemark() + "。\n");
            }
            appointmentRepository.save(appointmentForm);
            return new ApprovalResponse(1, "success");
        }
        catch (Exception e) {
            e.printStackTrace();
            return new ApprovalResponse(0, e.getMessage());
        }
    }
}
