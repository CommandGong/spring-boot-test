package com.example.springbootlogin;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordEncoderTest {
    
    @Test
    public void testPasswordEncoding() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "admin123";
        String encodedPassword = encoder.encode(rawPassword);
        
        System.out.println("原始密码: " + rawPassword);
        System.out.println("编码后的密码: " + encodedPassword);
        System.out.println("验证结果: " + encoder.matches(rawPassword, encodedPassword));
        
        // 测试数据库中的hash
        String dbHash = "$2a$10$slYQmyNdGzin7olVN3p5Be7DlH.PKZbv5H8KnzzVgXXbVxzy990qm";
        System.out.println("\n数据库中的密码hash: " + dbHash);
        System.out.println("admin123 是否匹配: " + encoder.matches(rawPassword, dbHash));
        System.out.println("admin 是否匹配: " + encoder.matches("admin", dbHash));
    }
}
