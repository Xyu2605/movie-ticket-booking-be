package com.ticket_booking.service.user_security;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.ticket_booking.dto.UserSecurityDto;
import com.ticket_booking.dto.response.FailureResult;
import com.ticket_booking.dto.response.LoginResult;
import com.ticket_booking.entity.User;
import com.ticket_booking.entity.UserSecurity;
import com.ticket_booking.enums.ErrorCode;
import com.ticket_booking.enums.RedisKey;
import com.ticket_booking.exception.ApiException;
import com.ticket_booking.mapper.UserSecurityMapper;
import com.ticket_booking.repository.UserSecurityRepository;
import com.ticket_booking.service.redis.RedisFailureCounterService;
import com.ticket_booking.service.redis.RedisService;
import com.ticket_booking.service.user.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j 
public class UserSecurityServiceImpl implements UserSecurityService{

    @Value("${app.security.login.max-failures}")
    private int maxFailures;

    @Value("${app.security.login.failure-window-seconds}")
    private int failureWindowSeconds;

    @Value("${app.security.login.lock-duration-seconds}")
    private int lockDurationSeconds;

    private final UserSecurityRepository userSecurityRepository;
    private final UserSecurityMapper userSecurityMapper;
    private final RedisFailureCounterService redisFailureCounterService;

    @Override
    public void assertNotLocked(UUID userId){
        Optional<Long> lockedUntilMinutes;
        try{
            lockedUntilMinutes = redisFailureCounterService.findLockedUntil(userId);
        } catch(DataAccessException e){
            log.warn("Redis unavailable, fallback to DB lock check: {}", e.getMessage());
            checkLockInDb(userId);
            return;
        }

        if(lockedUntilMinutes.isPresent() && lockedUntilMinutes.get() > System.currentTimeMillis()){
            long remainingMs = lockedUntilMinutes.get() - System.currentTimeMillis();
            long minutes = Math.max(1, (remainingMs + 59_999) / 60_000);
            throw buildLockedException(minutes);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserSecurityDto getUserSecurityDto(UUID userId){

        UserSecurity userSecurity = userSecurityRepository.findById(userId)
            .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
        UserSecurityDto dto = userSecurityMapper.toDto(userSecurity);
        return dto;
    }

    @Override
    public UserSecurity getUserSecurity(UUID userId){
        return userSecurityRepository.findById(userId).orElseThrow(()-> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    private void checkLockInDb(UUID userId){
        UserSecurityDto userSecurityDto = getUserSecurityDto(userId);
        if(userSecurityDto.lockedUntil() != null && userSecurityDto.lockedUntil().isAfter(Instant.now())){
            Duration remaining = Duration.between(Instant.now(), userSecurityDto.lockedUntil());
            throw buildLockedException(remaining.toMinutes());
        }
    }
    
    @Override
    @Transactional
    public void recordLoginFailures(UUID userId, String ip){
        UserSecurity userSecurity = getUserSecurity(userId);
        userSecurity.setLastFailedAt(Instant.now());
        userSecurity.setLastFailedIp(ip);

        try{
            FailureResult result = redisFailureCounterService.recordFailure(userId);
            log.info("Result: {}", result);
            if(result.locked()){
                Instant lockedUntil = Instant.ofEpochMilli(result.lockedUntil());
                log.warn("User {} locked until {}", userId, lockedUntil);
                userSecurity.setLockedUntil(lockedUntil);
                userSecurity.setFailedAttempts(0);
                userSecurity.setWindowStartedAt(null);
            }
        } catch(DataAccessException e){
            log.warn("Redis unavailable, counting in DB: {}", e.getMessage());
            recordLoginFailureToDb(userSecurity, ip);
        }
        userSecurityRepository.save(userSecurity);
    }



    private void recordLoginFailureToDb(UserSecurity userSecurity, String ip) {
        Instant now = Instant.now();

        boolean inWindow = userSecurity.getWindowStartedAt() != null && userSecurity.getWindowStartedAt().plusSeconds(failureWindowSeconds).isAfter(now);

        // Nếu vẫn trong khoảng thời gian giới hạn
        if (inWindow) {
            userSecurity.setFailedAttempts(userSecurity.getFailedAttempts() + 1);
        } else {
            // Nếu đã hết window thì bắt đầu lại

            userSecurity.setFailedAttempts(1);
            userSecurity.setWindowStartedAt(now);
        }

        // Nếu số lần đăng nhập sai đạt giới hạn
        if (userSecurity.getFailedAttempts() >= maxFailures) {
            userSecurity.setLockedUntil(now.plusSeconds(lockDurationSeconds));
            userSecurity.setFailedAttempts(0);
            userSecurity.setWindowStartedAt(null);
            log.warn("User {} LOCKED for {} seconds",userSecurity.getUserId(),lockDurationSeconds);
        }
    }


    @Override
    @Transactional
    public void resetLoginFailures(UUID userId){
        try{
            redisFailureCounterService.reset(userId);
        } catch(DataAccessException e){
            log.warn("Redis reset failed: {}", e.getMessage());
        }

        Optional<UserSecurity> userSecurity = userSecurityRepository.findById(userId);
        if(userSecurity.isPresent()){
            UserSecurity us = userSecurity.get();
            if(us.getLockedUntil() != null || us.getLastFailedIp() != null){
                us.setFailedAttempts(0);
                us.setWindowStartedAt(null);
                us.setLockedUntil(null);
                us.setLastFailedAt(null);
                us.setLastFailedIp(null);
                userSecurityRepository.save(us);
                log.debug("Reset failures for user {}", userId);
            }
        }
    }

    private ApiException buildLockedException(long remainingMinutes) {
        return new ApiException(ErrorCode.ACCOUNT_LOCKED,
            "Tài khoản tạm khóa do đăng nhập sai quá nhiều lần. " +
            "Vui lòng thử lại sau " + remainingMinutes + " phút.");
    }

}
