package com.ticket_booking.service.virtural_queue;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class VirtualQueueService {
    private final RedisTemplate<String, String> redisTemplate;


}
