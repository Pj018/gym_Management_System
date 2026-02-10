package com.fitzone.gym.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Data
public class WorkoutPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User member;

    @ManyToOne
    private User trainer;

    private String dayOfWeek;

    @OneToMany(cascade = CascadeType.ALL)
    private List<Exercise> exercises;
}
