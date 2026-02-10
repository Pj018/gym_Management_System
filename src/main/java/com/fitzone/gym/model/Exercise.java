package com.fitzone.gym.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Exercise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String setsReps;
    private String weight;
    private Integer restSeconds;
    private Boolean isCompleted = false;
}
