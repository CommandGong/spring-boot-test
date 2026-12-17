package com.example.springbootlogin.service;

import com.example.springbootlogin.entity.User;
import com.example.springbootlogin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = users.findByUsername(username)
                .filter(u -> Boolean.TRUE.equals(u.getIsActive()))
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));

        var principal = org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername()).password(user.getPassword());
        return Boolean.TRUE.equals(user.getIsAdmin())
                ? principal.authorities("ROLE_ADMIN", "profile:read", "users:read").build()
                : principal.authorities("ROLE_USER", "profile:read").build();
    }
}
