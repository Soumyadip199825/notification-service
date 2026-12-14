package com.soumyadip.notificationservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisService {

//    private final RedisTemplate<Object, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    public void saveValue(
            String key,
            String value) {

        stringRedisTemplate
                .opsForValue()
                .set(key, value);
    }

    public Object getValue(
            String key) {

        return stringRedisTemplate
                .opsForValue()
                .get(key);
    }
}
