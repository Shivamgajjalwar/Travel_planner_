package com.travelplanner.service.impl;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.travelplanner.dto.auth.ForgotPasswordRequest;
import com.travelplanner.dto.auth.ResetPasswordRequest;
import com.travelplanner.dto.auth.VerifyOtpRequest;
import com.travelplanner.entity.Otp;
import com.travelplanner.entity.User;
import com.travelplanner.exception.ResourceNotFoundException;
import com.travelplanner.repository.OtpRepository;
import com.travelplanner.repository.UserRepository;
import com.travelplanner.service.interfaces.OtpService;

@Service
@Transactional
public class OtpServiceImpl implements OtpService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int OTP_EXPIRY_MINUTES = 5;

    private final OtpRepository otpRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    public OtpServiceImpl(OtpRepository otpRepository,
                          UserRepository userRepository,
                          EmailService emailService,
                          PasswordEncoder passwordEncoder) {
        this.otpRepository = otpRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void sendOtp(ForgotPasswordRequest request) {
        String email = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with this email"));

        otpRepository.deleteByEmail(email);

        String otpValue = String.format("%06d", RANDOM.nextInt(1_000_000));
        Otp otp = new Otp();
        otp.setEmail(email);
        otp.setOtp(otpValue);
        otp.setExpiryTime(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        otp.setVerified(false);
        otpRepository.save(otp);

        String subject = "Travel Planner Password Reset OTP";
        String body = "Hello " + user.getName() + ",\n\n"
                + "Your OTP for resetting your password is: " + otpValue
                + "\n\nThis OTP is valid for " + OTP_EXPIRY_MINUTES + " minutes."
                + "\n\nDo not share this OTP with anyone."
                + "\n\nRegards,\nTravel Planner Team";

        emailService.sendEmail(email, subject, body);
    }

    @Override
    public boolean verifyOtp(VerifyOtpRequest request) {
        String email = normalizeEmail(request.getEmail());
        Optional<Otp> optionalOtp = otpRepository.findTopByEmailOrderByExpiryTimeDesc(email);

        if (optionalOtp.isEmpty()) {
            return false;
        }

        Otp otp = optionalOtp.get();
        if (!otp.getOtp().equals(request.getOtp().trim())
                || otp.isVerified()
                || otp.getExpiryTime().isBefore(LocalDateTime.now())) {
            return false;
        }

        otp.setVerified(true);
        otpRepository.save(otp);
        return true;
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        String email = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with this email"));

        Otp otp = otpRepository.findTopByEmailOrderByExpiryTimeDesc(email)
                .orElseThrow(() -> new IllegalArgumentException("OTP not found. Request a new OTP."));

        if (!otp.getOtp().equals(request.getOtp().trim())) {
            throw new IllegalArgumentException("Invalid OTP");
        }
        if (!otp.isVerified()) {
            throw new IllegalArgumentException("OTP is not verified");
        }
        if (otp.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("OTP has expired. Request a new OTP.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        otpRepository.deleteByEmail(email);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
