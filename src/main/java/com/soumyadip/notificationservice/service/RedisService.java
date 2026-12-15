package com.soumyadip.notificationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {

//    private final RedisTemplate<Object, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    public void saveValue(
            Long userId,
            Long unreadCount) {
        String value = String.valueOf(unreadCount);
        try{
            stringRedisTemplate
                    .opsForValue()
                    .set(generateKey(userId), value, Duration.ofMinutes(5));
            log.info("Unread count cached for userId={}", userId);
        }
        catch(Exception ex){
            log.error("Redis unavailable. UserId={} not updated in Redis.", userId, ex);
        }
    }

    public Long getValue(
            Long userId) {
        try{
            String value = stringRedisTemplate
                    .opsForValue()
                    .get(generateKey(userId));
            if(value!=null){
                log.info("Redis HIT for userId={}", userId);
                return Long.parseLong(value);
            }
            else{
                log.info("Redis MISS for userId={}", userId);
                return null;
            }
        }
        catch(Exception ex){
            log.error("Redis unavailable for userId={}", userId, ex);
            return null;
        }
    }
    public void delete(Long userId){
        try{
            stringRedisTemplate.delete(generateKey(userId));
        }
        catch(Exception ex){
            log.error("Redis unavailable. Unable to delete key for userId={}", userId, ex);
        }
    }
    String generateKey(Long userId){
        return "unread:"+userId;
    }
}
