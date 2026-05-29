package com.example.lms.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.lms.api.dto.LoginResponse;
import com.example.lms.domain.entity.User;
import com.example.lms.exception.BusinessException;
import com.example.lms.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Duration TOKEN_TTL = Duration.ofHours(2);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenStore tokenStore;

    public LoginResponse login(String username, String password) {
        User user = userMapper.selectOne(
            Wrappers.<User>lambdaQuery().eq(User::getUsername, username)
        );
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException("LOGIN_FAILED", "用户名或密码错误");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        tokenStore.save(token, user.getId(), TOKEN_TTL);
        return new LoginResponse(user.getId(), user.getUsername(), user.getRole(), token);
    }
}
