package com.fitzone.gym.controller;

import com.fitzone.gym.model.*;
import com.fitzone.gym.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkoutPlanRepository workoutRepository;

    @Autowired
    private DietPlanRepository dietRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @GetMapping("/member-data")
    public Map<String, Object> getMemberDashboardData(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        Map<String, Object> data = new HashMap<>();

        if (user != null) {
            data.put("user", user);
            List<Attendance> attendance = attendanceRepository.findByMember(user);
            data.put("attendance", attendance);

            long presentCount = attendance.stream().filter(Attendance::getIsPresent).count();
            data.put("attendanceRate", attendance.isEmpty() ? 0 : (presentCount * 100 / attendance.size()));

            data.put("workoutsCount", workoutRepository.findByMember(user).size());
            data.put("dietsCount", dietRepository.findByMember(user).size());
        }

        return data;
    }
}
