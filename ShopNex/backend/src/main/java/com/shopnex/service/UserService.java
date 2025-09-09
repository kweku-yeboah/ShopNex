package com.shopnex.service;

import com.shopnex.model.User;
import com.shopnex.model.UserRole;
import com.shopnex.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerUser(String name, String email, String password, String role, String firstName, String lastName) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already in use");
        }
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        // No need to setName manually; handled by entity
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));

        UserRole userRole;
        try {
            String roleToSet = "CUSTOMER".equalsIgnoreCase(role) ? "USER" : role;
            userRole = UserRole.valueOf(roleToSet.toUpperCase());
        } catch (IllegalArgumentException e) {
            userRole = UserRole.USER;
        }
        user.setRole(userRole);

        return userRepository.save(user);
    }

    public User authenticate(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        return user;
    }

    public User updateAvatar(String email, String avatar) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setAvatar(avatar);
        user.setUpdatedAt(java.time.LocalDateTime.now());
        return userRepository.save(user);
    }
    public void changePassword(String email, String currentPassword, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(java.time.LocalDateTime.now());
        userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}