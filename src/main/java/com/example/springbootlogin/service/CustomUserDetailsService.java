package com.example.springbootlogin.service;

import com.example.springbootlogin.entity.User;
import com.example.springbootlogin.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("加载用户信息: {}", username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.error("用户未找到: {}", username);
                    return new UsernameNotFoundException("用户未找到: " + username);
                });

        if (!user.getIsActive()) {
            log.warn("用户账户已禁用: {}", username);
            throw new UsernameNotFoundException("用户账户已禁用: " + username);
        }

        log.debug("用户加载成功: {}", username);
        log.debug("------------------ user.getUsername()-------------------: {}", user.getUsername());
        log.debug("------------------ user.getPassword()-------------------: {}", user.getPassword());
    //    log.debug("------------------ user.getAuthorities()-------------------: ",  user.getAuthorities());
        
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                new ArrayList<>() // 权限列表（暂时为空）
        );
    }
}
