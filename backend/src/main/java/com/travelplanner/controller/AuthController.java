package com.travelplanner.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.travelplanner.dto.auth.ForgotPasswordRequest;
import com.travelplanner.dto.auth.JwtResponse;
import com.travelplanner.dto.auth.LoginRequest;
import com.travelplanner.dto.auth.RegisterRequest;
import com.travelplanner.dto.auth.ResetPasswordRequest;
import com.travelplanner.dto.auth.VerifyOtpRequest;
import com.travelplanner.service.interfaces.AuthService;
import com.travelplanner.service.interfaces.OtpService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;

    public AuthController(AuthService authService,
                          OtpService otpService) {
        this.authService = authService;
        this.otpService = otpService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Validated @RequestBody RegisterRequest request) {

        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(
            @Validated @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @Validated @RequestBody ForgotPasswordRequest request) {

        otpService.sendOtp(request);

        return ResponseEntity.ok("OTP sent successfully.");
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(
            @Validated @RequestBody VerifyOtpRequest request) {

        boolean verified = otpService.verifyOtp(request);

        if (verified) {
            return ResponseEntity.ok("OTP verified successfully.");
        }

        return ResponseEntity.badRequest().body("Invalid or expired OTP.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Validated @RequestBody ResetPasswordRequest request) {

        otpService.resetPassword(request);

        return ResponseEntity.ok("Password reset successfully.");
    }
}