package com.example.lms.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenStore {

    private final StringRedisTemplate redisTemplate;
    private final Map<String, LocalToken> localTokens = new ConcurrentHashMap<>();

    public void save(String token, Long userId, Duration ttl) {
        String key = tokenKey(token);
        try {
            redisTemplate.opsForValue().set(key, String.valueOf(userId), ttl);
        } catch (DataAccessException ex) {
            log.warn("Redis is unavailable, token falls back to in-memory storage for local development.");
            localTokens.put(key, new LocalToken(String.valueOf(userId), Instant.now().plus(ttl)));
        }
    }

    public Long getUserId(String token) {
        String key = tokenKey(token);
        try {
            String value = redisTemplate.opsForValue().get(key);
            return value == null ? null : Long.valueOf(value);
        } catch (DataAccessException ex) {
            LocalToken localToken = localTokens.get(key);
            if (localToken == null || localToken.expired()) {
                localTokens.remove(key);
                return null;
            }
            return Long.valueOf(localToken.userId());
        }
    }

    private String tokenKey(String token) {
        return "lms:token:" + token;
    }

    private record LocalToken(String userId, Instant expiresAt) {
        private boolean expired() {
            return Instant.now().isAfter(expiresAt);
        }
    }
}
