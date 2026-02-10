package com.fitzone.gym.dto;

import com.fitzone.gym.model.User;
import lombok.Data;

@Data
public class RegisterRequest {
    private String fullName;
    private String email;
    private String password;
    private User.Role role;
}
