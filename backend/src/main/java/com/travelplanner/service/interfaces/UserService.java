package com.travelplanner.service.interfaces;

import com.travelplanner.dto.user.UpdateProfileRequest;
import com.travelplanner.dto.user.UserProfileResponse;

public interface UserService {

    UserProfileResponse getProfile(String email);

    UserProfileResponse updateProfile(String currentEmail, UpdateProfileRequest request);
}
