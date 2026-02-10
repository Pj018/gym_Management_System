package com.fitzone.gym.repository;

import com.fitzone.gym.model.Message;
import com.fitzone.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByRecipientOrderByTimestampDesc(User recipient);

    List<Message> findBySenderOrderByTimestampDesc(User sender);
}
