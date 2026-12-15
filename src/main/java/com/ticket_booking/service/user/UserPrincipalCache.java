package com.ticket_booking.service.user;

import java.time.Duration;
import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ticket_booking.dto.response.CachedUserPrincipal;
import com.ticket_booking.enums.RedisKey;
import com.ticket_booking.service.redis.RedisService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Service 
@Slf4j 
@RequiredArgsConstructor 
public class UserPrincipalCache {
    private static final Duration TTL = Duration.ofMinutes(3);

    private final RedisService<String, String, String> redisService;

    private final ObjectMapper objectMapper;

    public Optional<CachedUserPrincipal> get(String key){
        // String key = RedisKey.AUTH_PRINCIPAL + email.toLowerCase(Locale.ROOT);
        try{
            String value = redisService.get(key);
            if(value == null){
                log.warn("[CACHE MISS] key{}", key);
                return Optional.empty();
            }
            log.info("[CACHE HIT] key{}", key);
            CachedUserPrincipal cached = objectMapper.readValue( value, CachedUserPrincipal.class);
            return Optional.of(cached);
        } catch(DataAccessException e){
            log.warn("Redis read failed for principal cache: {}", e.getMessage());
            return Optional.empty();            
        } catch(Exception e){
            log.warn("Corrupt principal cache entry, evicting: {}", key);
            evict(key);
            return Optional.empty();            
        }
    }

    public void put(String key, CachedUserPrincipal principal) {
        try {
            // String key = RedisKey.AUTH_PRINCIPAL + email.toLowerCase(Locale.ROOT);
            String value = objectMapper.writeValueAsString(principal);
            redisService.set(key, value, TTL);
        } catch (DataAccessException e) {
            log.warn("Redis write failed for principal cache: {}", e.getMessage());
        }
    }

    public void evict(String key) {
        try {
            // String key = RedisKey.AUTH_PRINCIPAL + email.toLowerCase(Locale.ROOT);
            redisService.delete(key);
        } catch (DataAccessException e) {
            log.warn("Redis evict failed: {}", e.getMessage());
        }
    }
}
