package com.fitzone.gym.repository;

import com.fitzone.gym.model.Payment;
import com.fitzone.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByMember(User member);
}
