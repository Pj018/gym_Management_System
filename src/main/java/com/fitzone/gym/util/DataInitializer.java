package com.fitzone.gym.util;

import com.fitzone.gym.model.MembershipPlan;
import com.fitzone.gym.model.Payment;
import com.fitzone.gym.model.*;
import com.fitzone.gym.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

        @Autowired
        private MembershipPlanRepository planRepository;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private PaymentRepository paymentRepository;

        @Autowired
        private GymClassRepository gymClassRepository;

        @Autowired
        private WeightLogRepository weightLogRepository;

        @Autowired
        private PasswordEncoder passwordEncoder;

        @Override
        public void run(String... args) throws Exception {
                // Init Membership Plans
                if (planRepository.count() == 0) {
                        MembershipPlan basic = new MembershipPlan();
                        basic.setName("Basic");
                        basic.setMonthlyPrice(29.99);
                        basic.setYearlyPrice(299.99);
                        basic.setFeatures("Access to gym floor, Locker access, 1 Guest pass/mo");
                        planRepository.save(basic);

                        MembershipPlan pro = new MembershipPlan();
                        pro.setName("Pro");
                        pro.setMonthlyPrice(59.99);
                        pro.setYearlyPrice(599.99);
                        pro.setFeatures("All Basic features, Group classes, Sauna access, 5 Guest passes/mo");
                        planRepository.save(pro);

                        MembershipPlan elite = new MembershipPlan();
                        elite.setName("Elite");
                        elite.setMonthlyPrice(99.99);
                        elite.setYearlyPrice(999.99);
                        elite.setFeatures(
                                        "All Pro features, Personal trainer (2/mo), Nutrition plan, Unlimited Guest passes");
                        planRepository.save(elite);
                }

                // Init Admin
                if (!userRepository.existsByEmail("admin@fitzone.com")) {
                        User admin = new User();
                        admin.setFullName("System Admin");
                        admin.setEmail("admin@fitzone.com");
                        admin.setPassword(passwordEncoder.encode("admin123"));
                        admin.setRole(User.Role.ADMIN);
                        userRepository.save(admin);
                }

                // Init Trainers
                if (userRepository.countByRole(User.Role.TRAINER) == 0) {
                        // Alex
                        User alex = new User();
                        alex.setFullName("Alex Rivera");
                        alex.setEmail("alex@fitzone.com");
                        alex.setPassword(passwordEncoder.encode("trainer123"));
                        alex.setRole(User.Role.TRAINER);
                        alex.setSpecialization("Strength Specialist");
                        alex.setExperience("12 Years");
                        alex.setBio("Alex is a world-class athlete with over a decade of experience in strength and conditioning.");
                        alex.setCertifications(
                                        "Certified Strength & Conditioning Specialist (CSCS), NSCA Certified Personal Trainer");
                        alex.setRating("4.9/5");
                        alex.setTrainerTip(
                                        "Focus on form before heavy weights. Consistency is more important than intensity in the first 90 days.");
                        alex.setProfilePicture("https://images.unsplash.com/photo-1567013127542-490d757e51fc?w=400");
                        userRepository.save(alex);

                        // Sarah
                        User sarah = new User();
                        sarah.setFullName("Sarah Jenkins");
                        sarah.setEmail("sarah@fitzone.com");
                        sarah.setPassword(passwordEncoder.encode("trainer123"));
                        sarah.setRole(User.Role.TRAINER);
                        sarah.setSpecialization("Yoga Expert");
                        sarah.setExperience("8 Years");
                        sarah.setBio(
                                        "Sarah focuses on the harmony of body and mind. Her sessions focus on flexibility and mobility.");
                        sarah.setCertifications("500-HR RYT Yoga Instructor, Certified Mobility Specialist");
                        sarah.setRating("5.0/5");
                        sarah.setTrainerTip(
                                        "Listen to your breath. Allow your body to open naturally without forcing the posture.");
                        sarah.setProfilePicture("https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=400");
                        userRepository.save(sarah);

                        // Marcus
                        User marcus = new User();
                        marcus.setFullName("Marcus Chen");
                        marcus.setEmail("marcus@fitzone.com");
                        marcus.setPassword(passwordEncoder.encode("trainer123"));
                        marcus.setRole(User.Role.TRAINER);
                        marcus.setSpecialization("Cardio Specialist");
                        marcus.setExperience("6 Years");
                        marcus.setBio(
                                        "Marcus is the engine of FitZone. His HIIT and cardio blast sessions are legendary for results.");
                        marcus.setCertifications("NASM Corrective Exercise Specialist, HIIT Master Trainer");
                        marcus.setRating("4.8/5");
                        marcus.setTrainerTip(
                                        "Don’t stop when it hurts, stop when you’re done. Your mind gives up before your body does.");
                        marcus.setProfilePicture("https://images.unsplash.com/photo-1534438327276-14e5300c3a48?w=400");
                        userRepository.save(marcus);
                }

                // Init Demo Member & Payments
                if (!userRepository.existsByEmail("member@fitzone.com")) {
                        User member = new User();
                        member.setFullName("Prakash Jadhav");
                        member.setEmail("member@fitzone.com");
                        member.setPassword(passwordEncoder.encode("prakash123"));
                        member.setRole(User.Role.MEMBER);
                        member.setMembershipPlan(planRepository.findAll().stream()
                                        .filter(p -> p.getName().equals("Pro")).findFirst().orElse(null));
                        member.setMembershipExpiry(LocalDate.now().plusMonths(2));
                        userRepository.save(member);

                        // Seed Payments
                        Payment p1 = new Payment(null, member, 59.99, "Credit Card", "TXN123456", "SUCCESS",
                                        LocalDateTime.now().minusDays(30));
                        paymentRepository.save(p1);

                        Payment p2 = new Payment(null, member, 59.99, "PayPal", "TXN789012", "SUCCESS",
                                        LocalDateTime.now().minusDays(5));
                        paymentRepository.save(p2);

                        Payment p3 = new Payment(null, member, 99.99, "Credit Card", "TXN456789", "PENDING",
                                        LocalDateTime.now());
                        paymentRepository.save(p3);
                }

                // Seed Classes
                if (gymClassRepository.count() == 0) {
                        User trainer = userRepository.findAll().stream()
                                        .filter(u -> u.getRole() == User.Role.TRAINER)
                                        .findFirst().orElse(null);

                        GymClass yoga = new GymClass(null, "Morning Yoga", "Start your day with peaceful flow.",
                                        trainer,
                                        LocalDateTime.now().plusHours(24), 60, 15, 0, false);
                        gymClassRepository.save(yoga);

                        GymClass hiit = new GymClass(null, "Power HIIT",
                                        "High intensity interval training for maximum burn.", trainer,
                                        LocalDateTime.now().plusHours(48), 45, 20, 0, false);
                        gymClassRepository.save(hiit);

                        // Ongoing Demo Class
                        GymClass ongoing = new GymClass(null, "Live Combat Fit",
                                        "High energy martial arts inspired workout.", trainer,
                                        LocalDateTime.now().minusMinutes(20), 60, 25, 12, true);
                        gymClassRepository.save(ongoing);

                        // Completed Demo Class
                        GymClass completed = new GymClass(null, "Sunrise Stretch",
                                        "Calm morning flexibility session.", trainer,
                                        LocalDateTime.now().minusHours(5), 45, 15, 15, false);
                        gymClassRepository.save(completed);
                }

                // Seed Weight Logs for Demo Member
                if (weightLogRepository.count() == 0) {
                        userRepository.findByEmail("member@fitzone.com").ifPresent(m -> {
                                LocalDate d = LocalDate.now().minusMonths(2);
                                weightLogRepository.save(new WeightLog(null, m, 85.0, 22.5, d));
                                weightLogRepository.save(new WeightLog(null, m, 82.5, 21.0, d.plusWeeks(2)));
                                weightLogRepository.save(new WeightLog(null, m, 80.0, 19.5, d.plusMonths(1)));
                                weightLogRepository.save(new WeightLog(null, m, 78.5, 18.0, LocalDate.now()));
                        });
                }
        }
}
