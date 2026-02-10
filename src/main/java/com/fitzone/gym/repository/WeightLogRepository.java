package com.fitzone.gym.repository;

import com.fitzone.gym.model.User;
import com.fitzone.gym.model.WeightLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WeightLogRepository extends JpaRepository<WeightLog, Long> {
    List<WeightLog> findByMemberOrderByLogDateAsc(User member);
}
