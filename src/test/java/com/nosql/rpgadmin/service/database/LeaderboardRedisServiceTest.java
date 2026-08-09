package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.domain.redis.LeaderboardEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaderboardRedisServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ZSetOperations<String, String> zSetOperations;

    @Mock
    private RedisConnectionFactory redisConnectionFactory;

    @Mock
    private RedisConnection redisConnection;

    @InjectMocks
    private LeaderboardRedisService leaderboardRedisService;

    @BeforeEach
    void setUp() {
        // We do not strictly stub everything here because not all tests use zSetOperations
        // stubbing conditionally inside tests is better
    }

    @Test
    void testUpdatePlayerScore() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
        leaderboardRedisService.updatePlayerScore("boss", "season_1", "player1", 10.0);
        verify(zSetOperations).incrementScore("leaderboard:boss:season_1", "player1", 10.0);
    }

    @Test
    void testSetPlayerScore() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
        leaderboardRedisService.setPlayerScore("recharge", "season_2", "player2", 50.0);
        verify(zSetOperations).add("leaderboard:recharge:season_2", "player2", 50.0);
    }

    @Test
    void testGetPlayerScore() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
        when(zSetOperations.score("leaderboard:boss:season_1", "player1")).thenReturn(150.0);
        
        Double score = leaderboardRedisService.getPlayerScore("boss", "season_1", "player1");
        assertEquals(150.0, score);
    }

    @Test
    void testGetPlayerRank() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
        // reverseRank returns 0-based index
        when(zSetOperations.reverseRank("leaderboard:boss:season_1", "player1")).thenReturn(4L);
        
        Long rank = leaderboardRedisService.getPlayerRank("boss", "season_1", "player1");
        assertEquals(5L, rank); // should be 1-based
    }

    @Test
    void testGetTopPlayers() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
        
        ZSetOperations.TypedTuple<String> tuple1 = mock(ZSetOperations.TypedTuple.class);
        when(tuple1.getValue()).thenReturn("player1");
        when(tuple1.getScore()).thenReturn(200.0);
        
        when(zSetOperations.reverseRangeWithScores("leaderboard:boss:season_1", 0, 9))
                .thenReturn(Set.of(tuple1));
                
        List<LeaderboardEntry> result = leaderboardRedisService.getTopPlayers("boss", "season_1", 10);
        
        assertEquals(1, result.size());
        assertEquals("player1", result.get(0).getPlayerId());
        assertEquals(200.0, result.get(0).getScore());
        assertEquals(1L, result.get(0).getRank());
    }

    @Test
    void testGetTopPlayersEmpty() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
        when(zSetOperations.reverseRangeWithScores(anyString(), anyLong(), anyLong()))
                .thenReturn(Collections.emptySet());
                
        List<LeaderboardEntry> result = leaderboardRedisService.getTopPlayers("boss", "season_1", 10);
        assertTrue(result.isEmpty());
    }

    @Test
    void testSetSeasonTTL() {
        when(redisTemplate.expire(anyString(), any())).thenReturn(true);
        boolean result = leaderboardRedisService.setSeasonTTL("boss", "season_1", 30);
        assertTrue(result);
        verify(redisTemplate).expire(eq("leaderboard:boss:season_1"), any());
    }

    @Test
    void testIsDatabaseAvailable() {
        when(redisTemplate.getConnectionFactory()).thenReturn(redisConnectionFactory);
        when(redisConnectionFactory.getConnection()).thenReturn(redisConnection);
        when(redisConnection.ping()).thenReturn("PONG");
        
        boolean result = leaderboardRedisService.isDatabaseAvailable();
        assertTrue(result);
        verify(redisConnection).close(); // try-with-resources should close it
    }

    @Test
    void testResetSeason() {
        when(redisTemplate.delete("leaderboard:boss:season_1")).thenReturn(true);
        when(redisTemplate.delete("leaderboard:recharge:season_1")).thenReturn(true);
        
        boolean result = leaderboardRedisService.resetSeason("season_1");
        assertTrue(result);
    }
}
