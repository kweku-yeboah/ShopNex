package com.shopnex.controller;

import com.shopnex.dto.ChangePasswordRequest;
import com.shopnex.dto.UpdateAvatarRequest;
import com.shopnex.dto.UserResponse;
import com.shopnex.model.User;
import com.shopnex.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // Update avatar endpoint
    @PutMapping("/avatar")
    public UserResponse updateAvatar(
            @RequestBody UpdateAvatarRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        // userDetails.getUsername() returns the logged-in user's email
        User user = userService.updateAvatar(userDetails.getUsername(), request.getAvatar());
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getAvatar(),
                user.getCreatedAt().toString()
        );
    }

    // Change password endpoint
    @PostMapping("/change-password")
    public String changePassword(
            @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        userService.changePassword(
                userDetails.getUsername(),
                request.getCurrentPassword(),
                request.getNewPassword()
        );
        return "Password changed successfully";
    }
}