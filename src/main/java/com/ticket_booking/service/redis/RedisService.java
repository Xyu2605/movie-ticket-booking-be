package com.ticket_booking.service.redis;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.redis.core.script.RedisScript;

public interface RedisService<K, F, V> {
    
    void set(K key, V value);

    void set(K key, V value, Duration timeToLive);
    
    void setTimeToLive(K key, Long timeoutInDays);
    
    void hashSet(K key, F field, V value);

    boolean hashExists(K key, F field);

    V get(K key);

    public Map<F, V> getField(K key);

    V hashGet(K key,F field);

    List<V> hashGetByFieldPrefix(K key, String fieldPrefix);

    Set<F> getFieldPrefixes(K key);

    void delete(K key);

    void delete(K key, F fields);

    void delete(K key, List<F> fields);

    void expire(K key, Duration time);
    
    void evictAfterCommit(Collection<K> keys);

    <T> T execute(RedisScript<T> script,List<K> keys,Object... args);

    Object getHashValue(K key, Object hashKey);
}
