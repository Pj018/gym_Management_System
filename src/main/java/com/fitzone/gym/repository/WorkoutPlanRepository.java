package com.fitzone.gym.repository;

import com.fitzone.gym.model.WorkoutPlan;
import com.fitzone.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {
    List<WorkoutPlan> findByMember(User member);
}
