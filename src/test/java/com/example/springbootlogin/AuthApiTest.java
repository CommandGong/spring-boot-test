package com.example.springbootlogin;

import com.example.springbootlogin.config.SecurityConfig;
import com.example.springbootlogin.controller.*;
import com.example.springbootlogin.entity.User;
import com.example.springbootlogin.repository.UserRepository;
import com.example.springbootlogin.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({AuthController.class, AdminController.class})
@Import({
        SecurityConfig.class,
        CustomUserDetailsService.class,
        JwtTokenProvider.class,
        UserService.class
})
class AuthApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    PasswordEncoder encoder;

    @MockBean
    UserRepository users;

    User alice;

    @BeforeEach
    void setup() {
        alice = User.builder()
                .username("alice")
                .password(encoder.encode("practice123"))
                .build();
        when(users.findByUsername("alice")).thenReturn(Optional.of(alice));
    }

    @Test
    void loginAndRecheckPermissionsAcrossApps() throws Exception {
        var response = mvc.perform(post("/api/auth/login")
                        .header("Origin", "http://localhost:5173")
                        .contentType("application/json")
                        .content("""
                                {"username":"alice","password":"practice123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly("JWT_TOKEN", true))
                .andReturn()
                .getResponse();

        String token = new ObjectMapper()
                .readTree(response.getContentAsString())
                .get("token")
                .asText();
        Cookie cookie = new Cookie("JWT_TOKEN", token);

        mvc.perform(get("/api/auth/me")
                        .cookie(cookie)
                        .header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"))
                .andExpect(jsonPath("$.roles[0]").value("USER"))
                .andExpect(jsonPath("$.permissions[0]").value("profile:read"));

        String stats = "/api/admin/users/stats";
        mvc.perform(get(stats).cookie(cookie))
                .andExpect(status().isForbidden());

        alice.setIsAdmin(true);
        mvc.perform(get(stats)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        alice.setIsActive(false);
        mvc.perform(get("/api/auth/validate").cookie(cookie))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectInvalidCredentials() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("""
                                {"username":"alice","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/auth/validate")
                        .header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/auth/me")
                        .header("Origin", "https://untrusted.example"))
                .andExpect(status().isForbidden());
    }
}
