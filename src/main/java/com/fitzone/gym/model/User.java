package com.fitzone.gym.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String profilePicture;
    private String phoneNumber;

    // Health Details (Members)
    private Integer age;
    private Double weight; // in kg
    private Double height; // in cm
    private String gender;
    private String gymGoal; // Weight Loss, Muscle Gain, etc.

    // Trainer Details
    private String specialization;
    private String experience;
    private String bio;
    @Column(columnDefinition = "TEXT")
    private String certifications;
    private String rating;
    private String trainerTip; // Personal instruction/ethics

    // Membership
    @ManyToOne
    private MembershipPlan membershipPlan;
    private java.time.LocalDate membershipExpiry;

    private LocalDateTime createdAt;

    private String resetToken;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum Role {
        MEMBER, TRAINER, ADMIN
    }
}
