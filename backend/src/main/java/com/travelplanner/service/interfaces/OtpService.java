package com.travelplanner.service.interfaces;

import com.travelplanner.dto.auth.ForgotPasswordRequest;
import com.travelplanner.dto.auth.ResetPasswordRequest;
import com.travelplanner.dto.auth.VerifyOtpRequest;

public interface OtpService {

    void sendOtp(ForgotPasswordRequest request);

    boolean verifyOtp(VerifyOtpRequest request);

    void resetPassword(ResetPasswordRequest request);

}