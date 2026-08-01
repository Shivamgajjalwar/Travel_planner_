package com.travelplanner.dto.user;

import com.travelplanner.entity.Role;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponse {

    private Integer id;
    private String name;
    private String email;
    private Role role;

}
