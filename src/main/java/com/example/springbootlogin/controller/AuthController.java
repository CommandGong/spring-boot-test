package com.example.springbootlogin.controller;

import com.example.springbootlogin.config.JwtAuthenticationFilter;
import com.example.springbootlogin.dto.LoginRequest;
import com.example.springbootlogin.dto.RegisterRequest;
import com.example.springbootlogin.service.JwtTokenProvider;
import com.example.springbootlogin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService users;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokens;

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (blank(request.getUsername()) || blank(request.getEmail()) || blank(request.getPassword())
                || request.getPassword().length() < 8) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username, email and password (8+ characters) required"));
        }
        try {
            var user = users.registerUser(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("userId", user.getId(),
                    "username", user.getUsername(), "email", user.getEmail(), "message", "User registered successfully"));
        } catch (IllegalArgumentException | org.springframework.dao.DataIntegrityViolationException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid or duplicate registration"));
        }
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> login(@RequestBody LoginRequest request, jakarta.servlet.http.HttpServletRequest http) {
        if (blank(request.getUsername()) || blank(request.getPassword())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password required"));
        }
        try {
            var auth = authenticationManager.authenticate(UsernamePasswordAuthenticationToken
                    .unauthenticated(request.getUsername(), request.getPassword()));
            var user = users.findByUsername(auth.getName()).orElseThrow();
            String token = tokens.generateToken(auth.getName());
            var cookie = ResponseCookie.from(JwtAuthenticationFilter.JWT_COOKIE_NAME, token)
                    .httpOnly(true).secure(http.isSecure()).path("/").sameSite("Lax").build();
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(new LoginResult("Login successful", token, auth.getName(), user.getEmail(), user.getFullName()));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
    }

    public record LoginResult(String message, String token, String username, String email, String fullName) {}

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken csrf) {
        return Map.of("headerName", csrf.getHeaderName(), "token", csrf.getToken());
    }

    @GetMapping({"/validate", "/me"})
    public Map<String, Object> me(Authentication auth) {
        var authorities = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).sorted().toList();
        return Map.of("valid", true, "username", auth.getName(),
                "roles", authorities.stream().filter(a -> a.startsWith("ROLE_")).map(a -> a.substring(5)).toList(),
                "permissions", authorities.stream().filter(a -> !a.startsWith("ROLE_")).toList());
    }
}
