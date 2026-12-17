package com.example.springbootlogin;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderTest {
    @Test
    void verifiesPasswordWithoutStoringPlaintext() {
        var encoder = new BCryptPasswordEncoder();
        var hash = encoder.encode("practice123");
        assertNotEquals("practice123", hash);
        assertTrue(encoder.matches("practice123", hash));
        assertFalse(encoder.matches("incorrect", hash));
    }
}
