package com.example.controller;

import com.example.dto.*;
import com.example.service.ApprovalService;
import com.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/approval")
@CrossOrigin(origins = "*") // 允许跨域访问
public class ApprovalController {
    @Autowired
    private ApprovalService approvalService;

    @PostMapping("/getForm")
    public AppointmentFromResponse getForm(@RequestBody GetFormRequest request) {
        try {
            AppointmentFromResponse appointmentFromResponse = new AppointmentFromResponse();
            appointmentFromResponse.setAppointmentFormList(approvalService.getForm(request));
            if(appointmentFromResponse.getAppointmentFormList() == null)
                appointmentFromResponse.setCode(0);
            else appointmentFromResponse.setCode(1);
            return appointmentFromResponse;
        } catch (RuntimeException e) {
            return new AppointmentFromResponse(null,0);
        }
    }

    @PostMapping("/changeFormStatu")
    public ApprovalResponse changeFormStatu(@RequestBody ApprovalRequest approvalRequest)
    {
        return approvalService.changeFormStatu(approvalRequest);
    }
}
