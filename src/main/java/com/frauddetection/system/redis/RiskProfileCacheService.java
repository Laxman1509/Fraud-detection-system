package com.frauddetection.system.redis;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RiskProfileCacheService {

    private static final Duration VELOCITY_TTL = Duration.ofHours(1);
    private static final Duration PROFILE_TTL = Duration.ofDays(7);

    private final StringRedisTemplate redisTemplate;

    public RiskProfileCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public int incrementUserVelocity(String userId) {
        String key = "fraud:user:" + userId + ":velocity";
        Long count = redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, VELOCITY_TTL);
        return count == null ? 0 : count.intValue();
    }

    public String getLastUserLocation(String userId) {
        return redisTemplate.opsForValue().get("fraud:user:" + userId + ":last-location");
    }

    public String getLastDeviceLocation(String deviceId) {
        return redisTemplate.opsForValue().get("fraud:device:" + deviceId + ":last-location");
    }

    public void rememberProfile(String userId, String deviceId, String location) {
        redisTemplate.opsForValue().set("fraud:user:" + userId + ":last-location", location, PROFILE_TTL);
        redisTemplate.opsForValue().set("fraud:device:" + deviceId + ":last-location", location, PROFILE_TTL);
    }
}
