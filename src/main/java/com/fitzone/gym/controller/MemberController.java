package com.fitzone.gym.controller;

import com.fitzone.gym.model.*;
import com.fitzone.gym.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/member")
public class MemberController {

    @Autowired
    private TrainerAvailabilityRepository availabilityRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WeightLogRepository weightLogRepository;

    @Autowired
    private GymClassRepository gymClassRepository;

    @Autowired
    private ClassBookingRepository classBookingRepository;

    @Autowired
    private WorkoutPlanRepository workoutRepository;

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private DietPlanRepository dietRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private MembershipPlanRepository planRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @PostMapping("/subscribe/{planId}")
    public User subscribeToPlan(@PathVariable Long planId, Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        MembershipPlan plan = planRepository.findById(planId).orElseThrow();

        // Update User Membership
        user.setMembershipPlan(plan);
        user.setMembershipExpiry(LocalDate.now().plusMonths(1));
        User updatedUser = userRepository.save(user);

        // Record the Payment
        Payment payment = new Payment();
        payment.setMember(updatedUser);
        payment.setAmount(plan.getMonthlyPrice());
        payment.setPaymentMethod("Credit Card");
        payment.setTransactionId("TXN-" + System.currentTimeMillis());
        payment.setStatus("SUCCESS");
        paymentRepository.save(payment);

        // Send Notification
        Notification n = new Notification();
        n.setRecipient(user);
        n.setTitle("Membership Activated!");
        n.setMessage("You have successfully subscribed to the " + plan.getName() + " plan.");
        n.setType("BILLING");
        notificationRepository.save(n);

        return updatedUser;
    }

    @GetMapping("/workouts")
    public List<WorkoutPlan> getMyWorkouts(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        return workoutRepository.findByMember(user);
    }

    @PostMapping("/exercise/{id}/toggle")
    public Exercise toggleExercise(@PathVariable Long id) {
        Exercise ex = exerciseRepository.findById(id).orElseThrow();
        ex.setIsCompleted(!ex.getIsCompleted());
        return exerciseRepository.save(ex);
    }

    @GetMapping("/diets")
    public List<DietPlan> getMyDiets(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        return dietRepository.findByMember(user);
    }

    @PostMapping("/attendance/checkin")
    public Attendance checkIn(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        Attendance attendance = new Attendance();
        attendance.setMember(user);
        attendance.setDate(LocalDate.now());
        attendance.setIsPresent(true);
        return attendanceRepository.save(attendance);
    }

    @GetMapping("/attendance")
    public List<Attendance> getAttendance(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        return attendanceRepository.findByMember(user);
    }

    @PostMapping("/book-session")
    public Booking bookSession(@RequestParam Long availabilityId, Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        TrainerAvailability slot = availabilityRepository.findById(availabilityId)
                .orElseThrow(() -> new RuntimeException("Slot not found or already booked"));

        Booking booking = new Booking();
        booking.setMember(user);
        booking.setTrainer(slot.getTrainer());
        booking.setBookingDate(slot.getStartTime().toLocalDate());

        // Format time slot string
        java.time.format.DateTimeFormatter timeFormatter = java.time.format.DateTimeFormatter.ofPattern("hh:mm a");
        String period = slot.getStartTime().format(timeFormatter) + " - " + slot.getEndTime().format(timeFormatter);
        booking.setTimeSlot(period);

        booking.setStatus(Booking.BookingStatus.CONFIRMED); // Auto-confirm since it was an open slot

        availabilityRepository.delete(slot); // Consume the slot

        // Send Notification to Trainer
        Notification n = new Notification();
        n.setRecipient(slot.getTrainer());
        n.setTitle("New Booking");
        n.setMessage(user.getFullName() + " has booked your slot on " + booking.getBookingDate() + " at " + period);
        n.setType("BOOKING");
        notificationRepository.save(n); // Assuming notificationRepository is available in this class

        // Send Notification to Member
        Notification n2 = new Notification();
        n2.setRecipient(user);
        n2.setTitle("Booking Confirmed");
        n2.setMessage("You have successfully booked a session with " + slot.getTrainer().getFullName());
        n2.setType("BOOKING");
        notificationRepository.save(n2);

        return bookingRepository.save(booking);
    }

    @GetMapping("/bookings")
    public List<Booking> getMyBookings(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        return bookingRepository.findByMember(user);
    }

    @GetMapping("/trainers")
    public List<User> getTrainers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.Role.TRAINER)
                .toList();
    }

    @GetMapping("/payments")
    public List<Payment> getMyPayments(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        return paymentRepository.findByMember(user);
    }

    @GetMapping("/weight-logs")
    public List<WeightLog> getWeightLogs(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        return weightLogRepository.findByMemberOrderByLogDateAsc(user);
    }

    @GetMapping("/classes")
    public List<GymClass> getAvailableClasses() {
        return gymClassRepository.findByStartTimeAfterOrderByStartTimeAsc(java.time.LocalDateTime.now());
    }

    @PostMapping("/classes/{classId}/book")
    public String bookClass(@PathVariable Long classId, Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        GymClass gymClass = gymClassRepository.findById(classId).orElseThrow();

        if (classBookingRepository.existsByMemberAndGymClass(user, gymClass)) {
            return "Already booked";
        }

        if (gymClass.getCurrentEnrolled() >= gymClass.getCapacity()) {
            return "Class full";
        }

        ClassBooking booking = new ClassBooking();
        booking.setMember(user);
        booking.setGymClass(gymClass);
        classBookingRepository.save(booking);

        gymClass.setCurrentEnrolled(gymClass.getCurrentEnrolled() + 1);
        gymClassRepository.save(gymClass);

        // Send Notification
        Notification n = new Notification();
        n.setRecipient(user);
        n.setTitle("Class Joined");
        n.setMessage("Confirmed: You joined the " + gymClass.getClassName() + " class.");
        n.setType("BOOKING");
        notificationRepository.save(n);

        return "SUCCESS";
    }

    @GetMapping("/leaderboard")
    public List<Map<String, Object>> getLeaderboard() {
        List<User> members = userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.Role.MEMBER)
                .toList();

        return members.stream()
                .map(m -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", m.getFullName());

                    long attendanceCount = attendanceRepository.findByMember(m).size();
                    long completedExercises = workoutRepository.findByMember(m).stream()
                            .flatMap(w -> w.getExercises().stream())
                            .filter(e -> Boolean.TRUE.equals(e.getIsCompleted()))
                            .count();

                    // Simple Gamification: 10 pts per attendance, 5 pts per completed exercise
                    long score = (attendanceCount * 10) + (completedExercises * 5);

                    map.put("count", score);
                    map.put("avatar", m.getProfilePicture());
                    return map;
                })
                .sorted((a, b) -> Long.compare((long) b.get("count"), (long) a.get("count")))
                .limit(5)
                .toList();
    }

    @PostMapping("/weight-log")
    public WeightLog addWeightLog(@RequestParam Double weight, @RequestParam(required = false) Double bodyFat,
            Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();

        user.setWeight(weight);
        userRepository.save(user);

        WeightLog log = new WeightLog();
        log.setMember(user);
        log.setWeight(weight);
        log.setBodyFat(bodyFat);
        log.setLogDate(LocalDate.now());
        return weightLogRepository.save(log);
    }

    @GetMapping("/trainers/{id}/availability")
    public List<TrainerAvailability> getTrainerAvailability(@PathVariable Long id) {
        User trainer = userRepository.findById(id).orElseThrow();
        return availabilityRepository.findByTrainerAndStartTimeAfter(trainer, LocalDateTime.now());
    }
}
