package com.soumyadip.notificationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {

//    private final RedisTemplate<Object, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    public void saveValue(
            Long userId,
            Long unreadCount) {
        String key = "unread:" + userId;
        String value = String.valueOf(unreadCount);
        try{
            stringRedisTemplate
                    .opsForValue()
                    .set(key, value);
            log.info("Unread count cached for userId={}", userId);
        }
        catch(Exception ex){
            log.error("Redis unavailable. UserId={} not updated in Redis.", userId, ex);
        }
    }

    public String getValue(
            Long userId) {
        String key = "unread:" + userId;
        try{
            String value = stringRedisTemplate
                    .opsForValue()
                    .get(key);
            if(value!=null){
                log.info("Redis HIT for userId={}", userId);
            }
            else{
                log.info("Redis MISS for userId={}", userId);
            }
            return value;
        }
        catch(Exception ex){
            log.error("Redis unavailable for userId={}", userId, ex);
            return null;
        }
    }
}
