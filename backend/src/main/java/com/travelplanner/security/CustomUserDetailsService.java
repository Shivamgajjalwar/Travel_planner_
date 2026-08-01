package com.travelplanner.security;

import org.springframework.security.core.userdetails.User;
import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.travelplanner.repository.UserRepository;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        com.travelplanner.entity.User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found"));

        return new User(
        	    user.getEmail(),
        	    user.getPassword(),
	            user.getEnabled() == null || user.getEnabled(),
	            true,
	            true,
	            true,
        	    List.of(
        	        new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        	    )
        	);
    }
}
