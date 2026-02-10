package com.fitzone.gym.controller;

import com.fitzone.gym.model.Booking;
import com.fitzone.gym.model.WorkoutPlan;
import com.fitzone.gym.model.DietPlan;
import com.fitzone.gym.model.User;
import com.fitzone.gym.repository.BookingRepository;
import com.fitzone.gym.repository.WorkoutPlanRepository;
import com.fitzone.gym.repository.DietPlanRepository;
import com.fitzone.gym.repository.GymClassRepository;
import com.fitzone.gym.repository.UserRepository;
import com.fitzone.gym.model.Notification;
import com.fitzone.gym.repository.NotificationRepository;
import com.fitzone.gym.model.TrainerAvailability;
import com.fitzone.gym.model.GymClass;
import com.fitzone.gym.model.ClassBooking;
import com.fitzone.gym.repository.TrainerAvailabilityRepository;
import com.fitzone.gym.repository.ClassBookingRepository;
import com.fitzone.gym.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/trainer")
@PreAuthorize("hasRole('TRAINER')")
public class TrainerController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkoutPlanRepository workoutRepository;

    @Autowired
    private DietPlanRepository dietRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private GymClassRepository gymClassRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private TrainerAvailabilityRepository availabilityRepository;

    @Autowired
    private ClassBookingRepository classBookingRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @GetMapping("/bookings")
    public List<Booking> getMyBookings(Authentication auth) {
        User trainer = userRepository.findByEmail(auth.getName()).orElseThrow();
        return bookingRepository.findByTrainer(trainer);
    }

    @GetMapping("/members")
    public List<Map<String, Object>> getMyMembers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.Role.MEMBER)
                .map(u -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", u.getId());
                    map.put("fullName", u.getFullName());
                    map.put("email", u.getEmail());
                    map.put("hasWorkoutPlan", !workoutRepository.findByMember(u).isEmpty());
                    map.put("hasDietPlan", !dietRepository.findByMember(u).isEmpty());
                    return map;
                })
                .toList(); // Simplified for demo: Trainers can see all members
    }

    @GetMapping("/members/{id}/plans")
    public Map<String, Object> getMemberPlans(@PathVariable Long id) {
        User member = userRepository.findById(id).orElseThrow();
        Map<String, Object> plans = new HashMap<>();
        plans.put("workouts", workoutRepository.findByMember(member));
        plans.put("diets", dietRepository.findByMember(member));
        return plans;
    }

    @PostMapping("/workout")
    public WorkoutPlan assignWorkout(@RequestBody WorkoutPlan plan) {
        WorkoutPlan saved = workoutRepository.save(plan);
        createNotification(plan.getMember(), "New Workout Plan",
                "Your trainer has assigned a new " + plan.getDayOfWeek() + " workout.");
        return saved;
    }

    @PostMapping("/diet")
    public DietPlan assignDiet(@RequestBody DietPlan plan) {
        DietPlan saved = dietRepository.save(plan);
        createNotification(plan.getMember(), "New Diet Plan",
                "Your trainer has created a new meal plan for " + plan.getMealType() + ".");
        return saved;
    }

    @PostMapping("/bookings/{id}/confirm")
    public Booking confirmBooking(@PathVariable Long id, Authentication auth) {
        Booking booking = bookingRepository.findById(id).orElseThrow();
        User trainer = userRepository.findByEmail(auth.getName()).orElseThrow();

        if (!booking.getTrainer().getId().equals(trainer.getId())) {
            throw new RuntimeException("Not authorized to confirm this booking");
        }

        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        Booking saved = bookingRepository.save(booking);

        createNotification(booking.getMember(), "Session Confirmed", "Your session on " + booking.getBookingDate()
                + " has been confirmed by " + trainer.getFullName() + ".");

        return saved;
    }

    private void createNotification(User recipient, String title, String message) {
        Notification n = new Notification();
        n.setRecipient(recipient);
        n.setTitle(title);
        n.setMessage(message);
        n.setType("ALERT");
        notificationRepository.save(n);
    }

    @GetMapping("/classes")
    public List<GymClass> getMyClasses(Authentication auth) {
        User trainer = userRepository.findByEmail(auth.getName()).orElseThrow();
        return gymClassRepository.findByInstructorOrderByStartTimeDesc(trainer);
    }

    @GetMapping("/classes/{classId}/members")
    public List<User> getClassMembers(@PathVariable Long classId) {
        GymClass gymClass = gymClassRepository.findById(classId).orElseThrow();
        return classBookingRepository.findByGymClass(gymClass).stream()
                .map(ClassBooking::getMember)
                .toList();
    }

    @PostMapping("/classes/{id}/start")
    public GymClass startClass(@PathVariable Long id, Authentication auth) {
        GymClass gymClass = gymClassRepository.findById(id).orElseThrow();
        User trainer = userRepository.findByEmail(auth.getName()).orElseThrow();

        if (!gymClass.getInstructor().getId().equals(trainer.getId())) {
            throw new RuntimeException("Not authorized to start this class");
        }

        gymClass.setIsStarted(true);
        return gymClassRepository.save(gymClass);
    }

    @PostMapping("/classes/{id}/attendance/{memberId}")
    public com.fitzone.gym.model.Attendance markAttendance(@PathVariable Long id, @PathVariable Long memberId,
            Authentication auth) {
        GymClass gymClass = gymClassRepository.findById(id).orElseThrow();
        User trainer = userRepository.findByEmail(auth.getName()).orElseThrow();

        if (!gymClass.getInstructor().getId().equals(trainer.getId())) {
            throw new RuntimeException("Not authorized to mark attendance for this class");
        }

        User member = userRepository.findById(memberId).orElseThrow();
        com.fitzone.gym.model.Attendance attendance = new com.fitzone.gym.model.Attendance();
        attendance.setMember(member);
        attendance.setDate(LocalDate.now());
        attendance.setIsPresent(true);

        return attendanceRepository.save(attendance);
    }

    @PostMapping("/availability")
    public TrainerAvailability addAvailability(@RequestBody TrainerAvailability availability, Authentication auth) {
        User trainer = userRepository.findByEmail(auth.getName()).orElseThrow();
        availability.setTrainer(trainer);
        // Ensure availability is at least 1 hour long if not specified
        if (availability.getEndTime() == null) {
            availability.setEndTime(availability.getStartTime().plusHours(1));
        }
        return availabilityRepository.save(availability);
    }

    @GetMapping("/availability")
    public List<TrainerAvailability> getMyAvailability(Authentication auth) {
        User trainer = userRepository.findByEmail(auth.getName()).orElseThrow();
        return availabilityRepository.findByTrainerAndStartTimeAfter(trainer, java.time.LocalDateTime.now());
    }

    @DeleteMapping("/availability/{id}")
    public void deleteAvailability(@PathVariable Long id) {
        availabilityRepository.deleteById(id);
    }
}
