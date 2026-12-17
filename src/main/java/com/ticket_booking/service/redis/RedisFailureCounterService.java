package com.ticket_booking.service.redis;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import com.ticket_booking.dto.response.FailureResult;
import com.ticket_booking.enums.RedisKey;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisFailureCounterService {

    private final StringRedisTemplate stringRedisTemplate;
    private final RedisScript<List<Long>> recordFailureScript;

    @Value("${app.security.login.max-failures}")
    private int maxFailures;

    @Value("${app.security.login.failure-window-seconds}")
    private int failureWindowSeconds;

    @Value("${app.security.login.lock-duration-seconds}")
    private int lockDurationSeconds;

    public FailureResult recordFailure(UUID userId) {
        String key = loginFailureKey(userId);

        List<Long> result = stringRedisTemplate.execute(
                recordFailureScript,
                List.of(key),
                String.valueOf(maxFailures),
                String.valueOf(failureWindowSeconds * 1000L),
                String.valueOf(lockDurationSeconds * 1000L));

        if (result == null || result.size() != 3) {
            throw new IllegalStateException("Invalid redis response: " + result);
        }

        return new FailureResult(
                toLong(result.get(0)) == 1L,
                (int) toLong(result.get(1)),
                toLong(result.get(2)));
    }

    public Optional<Long> findLockedUntil(UUID userId) {
        Object value = stringRedisTemplate.opsForHash()
                .get(loginFailureKey(userId), "lockedUntil");
        if (value == null) {
            return Optional.empty();
        }
        long until = Long.parseLong(value.toString());
        return until > 0 ? Optional.of(until) : Optional.empty();
    }

    public void reset(UUID userId) {
        stringRedisTemplate.delete(loginFailureKey(userId));
    }

    private String loginFailureKey(UUID userId) {
        return RedisKey.RECORD_LOGIN_FAILURES + userId;
    }

    private long toLong(Object value) {
        if (value == null) {
            throw new IllegalStateException("Redis returned null element");
        }
        return ((Number) value).longValue();
    }
}