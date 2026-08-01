package com.travelplanner.dto.user;

import com.travelplanner.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserProfileResponse {

    private final Integer id;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String address;
    private final Role role;
}
