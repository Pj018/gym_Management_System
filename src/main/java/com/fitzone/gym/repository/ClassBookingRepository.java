package com.fitzone.gym.repository;

import com.fitzone.gym.model.ClassBooking;
import com.fitzone.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClassBookingRepository extends JpaRepository<ClassBooking, Long> {
    List<ClassBooking> findByMember(User member);

    boolean existsByMemberAndGymClass(User member, com.fitzone.gym.model.GymClass gymClass);

    List<ClassBooking> findByGymClass(com.fitzone.gym.model.GymClass gymClass);
}
