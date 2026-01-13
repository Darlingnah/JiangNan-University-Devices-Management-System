package com.example;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<AppointmentForm, Long> {
    List<AppointmentForm> getFormsByApplicantId(int id);
    List<AppointmentForm> getFormsByTypeAndProgress(User.Role role, int progress);
}
