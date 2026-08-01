package com.travelplanner.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.travelplanner.dto.auth.ChangePasswordRequest;
import com.travelplanner.dto.common.ApiResponse;
import com.travelplanner.dto.user.UpdateProfileRequest;
import com.travelplanner.dto.user.UserProfileResponse;
import com.travelplanner.service.interfaces.AuthService;
import com.travelplanner.service.interfaces.UserService;

@RestController
@RequestMapping({"/api/users", "/api/user"})
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(
            Authentication authentication) {

        UserProfileResponse profile = userService.getProfile(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully.", profile));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {

        UserProfileResponse profile = userService.updateProfile(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully.", profile));
    }
    
    @PutMapping("/change-password")
    public String changePassword(
            Authentication authentication,
            @RequestBody @Valid ChangePasswordRequest request) {

        return authService.changePassword(
                authentication.getName(),
                request);
    }
}
