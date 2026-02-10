package com.fitzone.gym.controller;

import com.fitzone.gym.model.MembershipPlan;
import com.fitzone.gym.repository.MembershipPlanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
public class MembershipPlanController {

    @Autowired
    private MembershipPlanRepository planRepository;

    @GetMapping
    public List<MembershipPlan> getPlans() {
        return planRepository.findAll();
    }
}
