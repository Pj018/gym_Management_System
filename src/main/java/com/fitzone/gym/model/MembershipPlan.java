package com.fitzone.gym.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class MembershipPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // Basic, Pro, Elite
    private Double monthlyPrice;
    private Double yearlyPrice;
    private String features; // JSON or comma separated
}
