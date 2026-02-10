package com.fitzone.gym.repository;

import com.fitzone.gym.model.Booking;
import com.fitzone.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByMember(User member);

    List<Booking> findByTrainer(User trainer);
}
