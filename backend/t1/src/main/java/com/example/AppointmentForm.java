package com.example;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "appointmentform")
public class AppointmentForm {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = true)
    private String remarks;

    @Column(nullable = false)
    private Integer progress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private User.Role type;

    @Column(nullable = false)
    private Integer deviceId;

    @Column(nullable = false)
    private Integer applicantId;
}
