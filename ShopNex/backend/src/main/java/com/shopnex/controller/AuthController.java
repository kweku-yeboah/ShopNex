package com.shopnex.controller;

import com.shopnex.dto.LoginResponse;
import com.shopnex.dto.SignupRequest;
import com.shopnex.dto.LoginRequest;
import com.shopnex.dto.UserResponse;
import com.shopnex.model.User;
import com.shopnex.service.UserService;
import com.shopnex.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody SignupRequest request) {
        try {
            User user = userService.registerUser(
                    request.getName(),
                    request.getEmail(),
                    request.getPassword(),
                    request.getRole(),
                    request.getFirstName(),
                    request.getLastName()
            );

            String accessToken = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
            String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

            UserResponse userResponse = new UserResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getName(),
                    user.getAvatar(),
                    user.getCreatedAt() != null ? user.getCreatedAt().toString() : null
            );

            Map<String, Object> response = new HashMap<>();
            response.put("user", userResponse);
            response.put("accessToken", accessToken);
            response.put("refreshToken", refreshToken);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            User user = userService.authenticate(request.getEmail(), request.getPassword());

            String accessToken = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
            String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

            UserResponse userResponse = new UserResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getName(),
                    user.getAvatar(),
                    user.getCreatedAt() != null ? user.getCreatedAt().toString() : null
            );

            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", accessToken);
            response.put("refreshToken", refreshToken);
            response.put("user", userResponse);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        try {
            String email = jwtUtil.extractEmail(refreshToken);

            if (!jwtUtil.isRefreshToken(refreshToken) || jwtUtil.extractExpiration(refreshToken).before(new java.util.Date())) {
                return ResponseEntity.status(401).body("Invalid or expired refresh token");
            }

            Optional<User> userOpt = userService.findByEmail(email);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(401).body("User not found");
            }
            User user = userOpt.get();

            String newAccessToken = jwtUtil.generateToken(email, user.getRole().name());
            return ResponseEntity.ok(Map.of("accessToken", newAccessToken));
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid refresh token");
        }
    }
}