package com.example.dto;

import com.example.AppointmentForm;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentFromResponse {
    List<AppointmentForm> appointmentFormList;
    int code;
}
