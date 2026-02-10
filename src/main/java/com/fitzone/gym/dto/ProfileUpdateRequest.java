package com.fitzone.gym.dto;

import lombok.Data;

@Data
public class ProfileUpdateRequest {
    private String fullName;
    private String phoneNumber;
    private String profilePicture;
    private Integer age;
    private Double weight;
    private Double height;
    private String gender;
    private String gymGoal;

    // Trainer specific fields
    private String specialization;
    private String experience;
    private String bio;
    private String certifications;
    private String trainerTip;
}
