package com.ticket_booking.service.redis;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service 
@RequiredArgsConstructor 
@Slf4j
public class RedisServiceImpl<K, F, V> implements RedisService<K, F, V>{

    private final RedisTemplate<K, V> redisTemplate;
    private final HashOperations<K, F, V> hashOperations;

    @Override 
    public void set(K key, V value){
        redisTemplate.opsForValue().set(key, value);
    }

    @Override
    public void set(K key, V value, Duration timeToLive) {
        redisTemplate.opsForValue().set(key, value, timeToLive);
    }

    @Override 
    public void setTimeToLive(K key, Long timeoutInDays){
        redisTemplate.expire(key, timeoutInDays, TimeUnit.DAYS);
    }

    @Override 
    public void hashSet(K key, F field, V value){
        hashOperations.put(key, field, value);
    }

    @Override 
    public boolean hashExists(K key, F field){
        return hashOperations.hasKey(key, field);
    }

    @Override 
    public V get(K key){
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public Map<F, V> getField(K key) {
        return hashOperations.entries(key);
    }

    @Override
    public V hashGet(K key, F field) {
        return hashOperations.get(key, field);
    }

    @Override 
    public List<V> hashGetByFieldPrefix(K key, String fieldPrefix) {
        List<V> objects = new ArrayList<>();

        Map<F, V> hashEntries = hashOperations.entries(key);

        for (Map.Entry<F, V> entry : hashEntries.entrySet()) { 
            if (entry.getKey() instanceof String field && field.startsWith(fieldPrefix)) { 
                objects.add(entry.getValue()); 
            } 
        }
        return objects;
    }
    
    @Override
    public Set<F> getFieldPrefixes(K key) {
        return hashOperations.entries(key).keySet();
    }

    @Override
    public void delete(K key) {
        redisTemplate.delete(key);
    }

    @Override
    public void delete(K key, F field) {
        hashOperations.delete(key, field);
    }

    @Override
    public void delete(K key, List<F> fields) {
        for (F field : fields) {
            hashOperations.delete(key, field);
        }
    }

    @Override
    public void expire(K key, Duration time){
        redisTemplate.expire(key, time);
    }

    @Override 
    public <T> T execute(RedisScript<T> script, List<K> keys,Object... args) {
        return redisTemplate.execute(script, keys, args);
    }

    @Override
    public Object getHashValue(K key, Object hashKey) {
        return redisTemplate.opsForHash().get(key, hashKey);
    }

    @Override
    public void evictAfterCommit(Collection<K> keys) {

        if (keys == null || keys.isEmpty()) {
            return;
        }

        Runnable evictionTask = () -> keys.forEach(this::tryEvict);

        if (!TransactionSynchronizationManager.isSynchronizationActive()
                || !TransactionSynchronizationManager.isActualTransactionActive()) {

            log.warn("No active transaction. Evicting cache immediately.");
            evictionTask.run();
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        evictionTask.run();
                    }
                }
        );
    }

    private void tryEvict(K key) {
        try {
            delete(key);
            log.info("[CACHE EVICT] key={}", key);
        } catch (Exception e) {
            log.warn("[Cache Error] Redis delete failed. key={}", key, e);
        }
    }
}
