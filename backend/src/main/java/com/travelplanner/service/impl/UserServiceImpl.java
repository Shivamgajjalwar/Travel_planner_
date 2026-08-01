package com.travelplanner.service.impl;

import com.travelplanner.dto.user.UpdateProfileRequest;
import com.travelplanner.dto.user.UserProfileResponse;
import com.travelplanner.entity.User;
import com.travelplanner.exception.ResourceNotFoundException;
import com.travelplanner.mapper.UserMapper;
import com.travelplanner.repository.UserRepository;
import com.travelplanner.service.interfaces.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public UserProfileResponse getProfile(String email) {
        User user = findUserByEmail(email);
        return userMapper.toUserProfileResponse(user);
    }

    @Override
    public UserProfileResponse updateProfile(String currentEmail, UpdateProfileRequest request) {
        User user = findUserByEmail(currentEmail);

        user.setName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());

        User updatedUser = userRepository.save(user);
        return userMapper.toUserProfileResponse(updatedUser);
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

}
