package com.travelplanner.service.interfaces;

import com.travelplanner.dto.auth.ChangePasswordRequest;
import com.travelplanner.dto.auth.JwtResponse;
import com.travelplanner.dto.auth.LoginRequest;
import com.travelplanner.dto.auth.RegisterRequest;

public interface AuthService {

    String register(RegisterRequest request);

    JwtResponse login(LoginRequest request);

    String changePassword(String email, ChangePasswordRequest request);

}