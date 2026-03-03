package org.xdclass.mockdemo.services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class UserProfileService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 实时分析：累加用户兴趣标签权重
     * Redis 结构：Hash -> Key: user:profile:{userId}, Field: {tag}, Value: {score}
     */
    public void incrementTagScore(String userId, String tag) {
        String key = "user:profile:" + userId;
        stringRedisTemplate.opsForHash().increment(key, tag, 1);
    }

    /**
     * 获取用户实时画像数据
     */
    public Map<Object, Object> getUserProfile(String userId) {
        String key = "user:profile:" + userId;
        return stringRedisTemplate.opsForHash().entries(key);
    }


}
