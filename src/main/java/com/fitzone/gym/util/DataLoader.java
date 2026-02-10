package com.fitzone.gym.util;

import com.fitzone.gym.model.*;
import com.fitzone.gym.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private MembershipPlanRepository planRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkoutPlanRepository workoutRepository;

    @Autowired
    private DietPlanRepository dietRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (planRepository.count() == 0) {
            MembershipPlan basic = new MembershipPlan();
            basic.setName("Basic");
            basic.setMonthlyPrice(29.0);
            basic.setYearlyPrice(278.0);
            basic.setFeatures("24/7 Access, Standard Locker, Free Wi-Fi");
            planRepository.save(basic);

            MembershipPlan pro = new MembershipPlan();
            pro.setName("Pro");
            pro.setMonthlyPrice(59.0);
            pro.setYearlyPrice(566.0);
            pro.setFeatures("Everything in Basic, Diet Support, 1 Session/mo");
            planRepository.save(pro);

            MembershipPlan elite = new MembershipPlan();
            elite.setName("Elite");
            elite.setMonthlyPrice(99.0);
            elite.setYearlyPrice(950.0);
            elite.setFeatures("Everything in Pro, Dedicated Trainer, SPA Access");
            planRepository.save(elite);
            System.out.println("FitZone initial membership plans seeded.");
        }

        // Seed Default Admin
        if (userRepository.findByEmail("admin@fitzone.com").isEmpty()) {
            User admin = new User();
            admin.setFullName("System Admin");
            admin.setEmail("admin@fitzone.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
            System.out.println("Default Admin seeded: admin@fitzone.com / admin123");
        }

        // Seed Default Trainer
        if (userRepository.findByEmail("trainer@fitzone.com").isEmpty()) {
            User trainer = new User();
            trainer.setFullName("Alex Rivera");
            trainer.setEmail("trainer@fitzone.com");
            trainer.setPassword(passwordEncoder.encode("trainer123"));
            trainer.setRole(User.Role.TRAINER);
            userRepository.save(trainer);
            System.out.println("Default Trainer seeded: trainer@fitzone.com / trainer123");
        }

        // Seed a demo member with data
        if (userRepository.findByEmail("member@fitzone.com").isEmpty()) {
            User member = new User();
            member.setFullName("Demo Member");
            member.setEmail("member@fitzone.com");
            member.setPassword(passwordEncoder.encode("member123"));
            member.setRole(User.Role.MEMBER);
            member = userRepository.save(member);

            // Assign a workout
            WorkoutPlan wp = new WorkoutPlan();
            wp.setMember(member);
            wp.setDayOfWeek("Monday");

            Exercise ex = new Exercise();
            ex.setName("Bench Press");
            ex.setSetsReps("4x10");
            ex.setWeight("60kg");

            wp.setExercises(List.of(ex));
            workoutRepository.save(wp);

            // Assign a diet
            DietPlan dp = new DietPlan();
            dp.setMember(member);
            dp.setMealType("Breakfast");
            dp.setFoodItems("Oats and Protein Shake");
            dp.setCalories(450);
            dp.setProtein(30);
            dp.setCarbs(40);
            dp.setFats(10);
            dietRepository.save(dp);

            System.out.println("Demo Member seeded: member@fitzone.com / member123");
        }
    }
}
