package com.fitzone.gym.repository;

import com.fitzone.gym.model.Attendance;
import com.fitzone.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByMember(User member);
}
