package com.fitzone.gym.controller;

import com.fitzone.gym.model.Attendance;
import com.fitzone.gym.model.Booking;
import com.fitzone.gym.model.GymClass;
import com.fitzone.gym.model.Payment;
import com.fitzone.gym.model.User;
import com.fitzone.gym.dto.ManualPaymentRequest;
import com.fitzone.gym.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private GymClassRepository gymClassRepository;

    @GetMapping("/stats")
    public Map<String, Object> getAdminStats() {
        Map<String, Object> stats = new HashMap<>();
        long totalMembers = userRepository.countByRole(User.Role.MEMBER);
        long totalTrainers = userRepository.countByRole(User.Role.TRAINER);

        List<Payment> allPayments = paymentRepository.findAll();
        double totalRevenue = allPayments.stream()
                .filter(p -> "SUCCESS".equals(p.getStatus()))
                .mapToDouble(Payment::getAmount)
                .sum();

        stats.put("totalMembers", totalMembers);
        stats.put("totalTrainers", totalTrainers);
        stats.put("totalRevenue", totalRevenue);
        stats.put("totalBookings", bookingRepository.count());
        stats.put("attendanceToday", attendanceRepository.findAll().stream()
                .filter(a -> a.getDate().equals(LocalDate.now())).count());

        // Monthly Revenue for Chart (Last 6 months)
        List<Double> monthlyRevenue = new ArrayList<>();
        List<String> monthLabels = new ArrayList<>();
        LocalDate now = LocalDate.now();

        for (int i = 5; i >= 0; i--) {
            LocalDate monthStart = now.minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);

            double monthSum = allPayments.stream()
                    .filter(p -> "SUCCESS".equals(p.getStatus()))
                    .filter(p -> {
                        LocalDate payDate = p.getTimestamp().toLocalDate();
                        return (payDate.isEqual(monthStart) || payDate.isAfter(monthStart)) &&
                                (payDate.isEqual(monthEnd) || payDate.isBefore(monthEnd));
                    })
                    .mapToDouble(Payment::getAmount)
                    .sum();

            monthlyRevenue.add(monthSum);
            monthLabels.add(monthStart.getMonth().name().substring(0, 3));
        }
        stats.put("revenueLabels", monthLabels);
        stats.put("revenueData", monthlyRevenue);

        return stats;
    }

    @GetMapping("/payments")
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @PostMapping("/payments/manual")
    public Payment recordManualPayment(@RequestBody ManualPaymentRequest request) {
        User member = userRepository.findById(request.getMemberId())
                .orElseThrow(() -> new RuntimeException("Member not found"));

        Payment payment = new Payment();
        payment.setMember(member);
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus("SUCCESS");
        payment.setTimestamp(LocalDateTime.now());

        if (request.getTransactionId() != null && !request.getTransactionId().isEmpty()) {
            payment.setTransactionId(request.getTransactionId());
        } else {
            payment.setTransactionId("MAN-" + System.currentTimeMillis());
        }

        return paymentRepository.save(payment);
    }

    @GetMapping("/trainer-performance")
    public List<Map<String, Object>> getTrainerPerformance() {
        List<User> trainers = userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.Role.TRAINER)
                .toList();

        return trainers.stream().map(t -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", t.getId());
            map.put("name", t.getFullName());
            map.put("email", t.getEmail());

            long sessions = bookingRepository.findAll().stream()
                    .filter(b -> b.getTrainer() != null && b.getTrainer().getId().equals(t.getId())
                            && b.getStatus() == Booking.BookingStatus.CONFIRMED)
                    .count();

            map.put("sessionsCompleted", sessions);
            map.put("rating", 4.8); // Simulated rating
            map.put("estimatedPay", sessions * 25.0); // $25 per session
            return map;
        }).toList();
    }

    @GetMapping("/members")
    public List<User> getAllMembers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.Role.MEMBER)
                .collect(Collectors.toList());
    }

    @GetMapping("/trainers")
    public List<User> getAllTrainers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.Role.TRAINER)
                .collect(Collectors.toList());
    }

    @PostMapping("/classes")
    public GymClass createClass(@RequestBody GymClass gymClass) {
        if (gymClass.getInstructor() != null && gymClass.getInstructor().getId() != null) {
            User instructor = userRepository.findById(gymClass.getInstructor().getId()).orElse(null);
            gymClass.setInstructor(instructor);
        }
        return gymClassRepository.save(gymClass);
    }

    @GetMapping("/classes")
    public List<GymClass> getAllClasses() {
        return gymClassRepository.findAll();
    }

    @DeleteMapping("/classes/{id}")
    public void deleteClass(@PathVariable Long id) {
        gymClassRepository.deleteById(id);
    }

    @DeleteMapping("/user/{id}")
    public void deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
    }

    @GetMapping("/reports/members/csv")
    public void downloadMemberReport(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"members_report.csv\"");
        PrintWriter writer = response.getWriter();
        writer.println("ID,Name,Email,Role,Join Date");

        List<User> members = userRepository.findAll().stream()
                .filter(u -> u.getRole() == User.Role.MEMBER).collect(Collectors.toList());

        for (User member : members) {
            writer.printf("%d,\"%s\",\"%s\",%s,%s%n",
                    member.getId(), member.getFullName(), member.getEmail(), member.getRole(), member.getCreatedAt());
        }
    }

    @GetMapping("/reports/revenue/csv")
    public void downloadRevenueReport(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"revenue_report.csv\"");
        PrintWriter writer = response.getWriter();
        writer.println("Transaction ID,Member,Amount,Date,Status");

        List<Payment> payments = paymentRepository.findAll();

        for (Payment payment : payments) {
            writer.printf("\"%s\",\"%s\",%.2f,%s,%s%n",
                    payment.getTransactionId(),
                    payment.getMember() != null ? payment.getMember().getFullName() : "Unknown",
                    payment.getAmount(),
                    payment.getTimestamp(),
                    payment.getStatus());
        }
    }

    @GetMapping("/reports/attendance/csv")
    public void downloadAttendanceReport(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"attendance_report.csv\"");
        PrintWriter writer = response.getWriter();
        writer.println("ID,Member,Date,Status");

        List<Attendance> records = attendanceRepository.findAll();

        for (Attendance record : records) {
            writer.printf("%d,\"%s\",%s,%s%n",
                    record.getId(),
                    record.getMember() != null ? record.getMember().getFullName() : "Unknown",
                    record.getDate(),
                    Boolean.TRUE.equals(record.getIsPresent()) ? "Present" : "Absent");
        }
    }
}
