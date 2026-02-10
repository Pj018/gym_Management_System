package com.fitzone.gym.repository;

import com.fitzone.gym.model.TrainerAvailability;
import com.fitzone.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface TrainerAvailabilityRepository extends JpaRepository<TrainerAvailability, Long> {
    List<TrainerAvailability> findByTrainerAndStartTimeAfter(User trainer, LocalDateTime now);

    List<TrainerAvailability> findByTrainer(User trainer);
}
