package com.fitzone.gym.controller;

import com.fitzone.gym.model.Message;
import com.fitzone.gym.model.User;
import com.fitzone.gym.repository.MessageRepository;
import com.fitzone.gym.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/inbox")
    public List<Message> getInbox(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        return messageRepository.findByRecipientOrderByTimestampDesc(user);
    }

    @PostMapping("/send")
    public Message sendMessage(@RequestParam Long recipientId, @RequestParam String content, Authentication auth) {
        User sender = userRepository.findByEmail(auth.getName()).orElseThrow();
        User recipient = userRepository.findById(recipientId).orElseThrow();

        Message msg = new Message();
        msg.setSender(sender);
        msg.setRecipient(recipient);
        msg.setContent(content);

        return messageRepository.save(msg);
    }
}
