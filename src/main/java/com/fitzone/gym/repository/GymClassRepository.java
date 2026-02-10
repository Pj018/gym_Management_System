package com.fitzone.gym.repository;

import com.fitzone.gym.model.GymClass;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDateTime;

public interface GymClassRepository extends JpaRepository<GymClass, Long> {
    List<GymClass> findByStartTimeAfterOrderByStartTimeAsc(LocalDateTime time);

    List<GymClass> findByInstructorOrderByStartTimeDesc(com.fitzone.gym.model.User instructor);
}
