package com.fitzone.gym.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class DietPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User member;

    private String mealType; // Breakfast, Lunch, Snack, Dinner
    private String foodItems;
    private Integer calories;
    private Integer protein;
    private Integer carbs;
    private Integer fats;
}
