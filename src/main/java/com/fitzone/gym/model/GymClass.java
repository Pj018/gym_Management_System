package com.fitzone.gym.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "gym_classes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GymClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String className;
    private String description;

    @ManyToOne
    private User instructor;

    private LocalDateTime startTime;
    private Integer durationMinutes;
    private Integer capacity;
    private Integer currentEnrolled = 0;
    private Boolean isStarted = false;
}
