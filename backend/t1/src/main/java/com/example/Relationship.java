package com.example;

import jakarta.persistence.*;
import lombok.Data;

@Table(name = "relationship")
@Entity
@Data
public class Relationship {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String StuId;

    @Column(nullable = false)
    private String major;

    @Column(nullable = false)
    private int leaderId;
}
