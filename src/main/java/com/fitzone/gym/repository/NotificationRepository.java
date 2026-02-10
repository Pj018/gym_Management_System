package com.fitzone.gym.repository;

import com.fitzone.gym.model.Notification;
import com.fitzone.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientOrderByTimestampDesc(User recipient);

    long countByRecipientAndIsReadFalse(User recipient);
}
