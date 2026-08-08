package com.nosql.rpgadmin.service;

import com.nosql.rpgadmin.service.database.HotItemCacheServiceDocker;
import com.nosql.rpgadmin.service.unavailable.HotItemCacheServiceUnavailable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HotItemCacheServiceUnitTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private RedisConnectionFactory redisConnectionFactory;

    @Mock
    private RedisConnection redisConnection;

    @InjectMocks
    private HotItemCacheServiceDocker hotItemCacheServiceDocker;

    @InjectMocks
    private HotItemCacheServiceUnavailable hotItemCacheServiceUnavailable;

    @Test
    void dockerService_shouldReturnFalseWhenRedisIsDown() {
        when(redisTemplate.getConnectionFactory()).thenReturn(redisConnectionFactory);
        when(redisConnectionFactory.getConnection()).thenThrow(new RuntimeException("Connection refused"));

        assertThat(hotItemCacheServiceDocker.isDatabaseAvailable()).isFalse();
        assertThat(hotItemCacheServiceDocker.getHotItems()).isEmpty();
        assertThat(hotItemCacheServiceDocker.clearCache()).isFalse();
        assertThat(hotItemCacheServiceDocker.rebuildCacheFromMongo()).isFalse();
    }

    @Test
    void unavailableService_shouldAlwaysReturnFalseOrEmpty() {
        assertThat(hotItemCacheServiceUnavailable.isDatabaseAvailable()).isFalse();
        assertThat(hotItemCacheServiceUnavailable.getHotItems()).isEmpty();
        assertThat(hotItemCacheServiceUnavailable.clearCache()).isFalse();
        assertThat(hotItemCacheServiceUnavailable.rebuildCacheFromMongo()).isFalse();
    }
}
