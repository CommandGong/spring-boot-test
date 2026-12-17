package com.example.springbootlogin.controller;

import com.example.springbootlogin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AdminController {
    private final UserService users;

    @GetMapping("/api/admin/users/stats")
    public Map<String, Long> stats() {
        return Map.of("total", users.countUsers(), "active", users.countActiveUsers());
    }
}
