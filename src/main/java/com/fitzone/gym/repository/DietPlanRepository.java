package com.fitzone.gym.repository;

import com.fitzone.gym.model.DietPlan;
import com.fitzone.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DietPlanRepository extends JpaRepository<DietPlan, Long> {
    List<DietPlan> findByMember(User member);
}
