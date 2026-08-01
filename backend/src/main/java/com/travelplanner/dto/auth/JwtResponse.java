package com.travelplanner.dto.auth;

import com.travelplanner.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtResponse {

    private String token;
    private Integer id;
    private String name;
    private String email;
    private Role role;
}
