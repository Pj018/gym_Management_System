package com.fitzone.gym.controller;

import com.fitzone.gym.model.User;
import com.fitzone.gym.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import com.fitzone.gym.service.FileStorageService;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("/me")
    public User getCurrentUser(Authentication authentication) {
        if (authentication == null)
            return null;
        return userRepository.findByEmail(authentication.getName()).orElse(null);
    }

    @PostMapping("/update-profile")
    public User updateProfile(@RequestBody com.fitzone.gym.dto.ProfileUpdateRequest request,
            Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        user.setFullName(request.getFullName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setAge(request.getAge());
        user.setWeight(request.getWeight());
        user.setHeight(request.getHeight());
        user.setGender(request.getGender());
        user.setGymGoal(request.getGymGoal());

        // Update trainer fields if applicable
        if (user.getRole() == User.Role.TRAINER) {
            user.setSpecialization(request.getSpecialization());
            user.setExperience(request.getExperience());
            user.setBio(request.getBio());
            user.setCertifications(request.getCertifications());
            user.setTrainerTip(request.getTrainerTip());
        }

        if (request.getProfilePicture() != null) {
            user.setProfilePicture(request.getProfilePicture());
        }
        return userRepository.save(user);
    }

    @PostMapping("/upload-photo")
    public ResponseEntity<?> uploadPhoto(@RequestParam("file") MultipartFile file, Authentication auth) {
        String filename = fileStorageService.save(file);

        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        // Save the public URL path
        user.setProfilePicture("/uploads/" + filename);
        userRepository.save(user);

        return ResponseEntity.ok("/uploads/" + filename);
    }
}
