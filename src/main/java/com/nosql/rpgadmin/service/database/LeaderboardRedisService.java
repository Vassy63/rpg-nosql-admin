package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.domain.redis.LeaderboardEntry;
import com.nosql.rpgadmin.service.port.LeaderboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Implementation dịch vụ Bảng xếp hạng trên Redis sử dụng Cấu trúc dữ liệu Sorted Set (ZSET).
 * 
 * Key Pattern:
 * - Boss Kills: leaderboard:boss:{season} (VD: leaderboard:boss:season_1)
 * - Top Recharge: leaderboard:recharge:{season} (VD: leaderboard:recharge:season_1)
 */
@Service
@Primary
@Profile("docker")
@Slf4j
@RequiredArgsConstructor
public class LeaderboardRedisService implements LeaderboardService {

    private final StringRedisTemplate redisTemplate;

    /**
     * Tạo Redis Key theo chuẩn: leaderboard:{type}:{season}
     */
    private String buildKey(String type, String season) {
        String normalizedType = type != null ? type.toLowerCase().trim() : "boss";
        if (normalizedType.equals("topup") || normalizedType.equals("recharge")) {
            normalizedType = "recharge";
        } else if (normalizedType.equals("boss_kill") || normalizedType.equals("boss")) {
            normalizedType = "boss";
        }

        String normalizedSeason = season != null && !season.trim().isEmpty() ? season.trim() : "season_1";
        if (!normalizedSeason.startsWith("season_") && !normalizedSeason.equals("current")) {
            normalizedSeason = "season_" + normalizedSeason;
        }

        return String.format("leaderboard:%s:%s", normalizedType, normalizedSeason);
    }

    /**
     * 1. Cập nhật/Cộng dồn điểm nhanh cho người chơi (ZINCRBY)
     */
    @Override
    public void updatePlayerScore(String type, String season, String playerId, double scoreDelta) {
        String key = buildKey(type, season);
        redisTemplate.opsForZSet().incrementScore(key, playerId, scoreDelta);
        log.info("ZINCRBY: Incremented score for player {} by {} in ZSET key {}", playerId, scoreDelta, key);
    }

    /**
     * 1b. Ghi đè/Cập nhật điểm trực tiếp cho người chơi (ZADD)
     */
    @Override
    public void setPlayerScore(String type, String season, String playerId, double score) {
        String key = buildKey(type, season);
        redisTemplate.opsForZSet().add(key, playerId, score);
        log.info("ZADD: Set score for player {} to {} in ZSET key {}", playerId, score, key);
    }

    /**
     * 4. Tra cứu điểm số hiện tại của người chơi (ZSCORE)
     */
    @Override
    public Double getPlayerScore(String type, String season, String playerId) {
        String key = buildKey(type, season);
        Double score = redisTemplate.opsForZSet().score(key, playerId);
        log.debug("ZSCORE: Score for player {} in key {}: {}", playerId, key, score);
        return score;
    }

    /**
     * 3. Tra cứu thứ hạng chính xác của một người chơi (ZREVRANK)
     * Trả về thứ hạng 1-indexed (Hạng 1, Hạng 2,...). Return null nếu chưa xếp hạng.
     */
    @Override
    public Long getPlayerRank(String type, String season, String playerId) {
        String key = buildKey(type, season);
        Long rankZeroBased = redisTemplate.opsForZSet().reverseRank(key, playerId);
        if (rankZeroBased == null) {
            return null;
        }
        Long rankOneBased = rankZeroBased + 1;
        log.debug("ZREVRANK: Player {} rank in key {}: {} (1-indexed)", playerId, key, rankOneBased);
        return rankOneBased;
    }

    /**
     * 2. Lấy danh sách Top N người chơi có điểm cao nhất (ZREVRANGE / ZREVRANGEBYSCORE)
     */
    @Override
    public List<LeaderboardEntry> getTopPlayers(String type, String season, int top) {
        String key = buildKey(type, season);
        Set<ZSetOperations.TypedTuple<String>> typedTuples = 
                redisTemplate.opsForZSet().reverseRangeWithScores(key, 0, top - 1);

        if (typedTuples == null || typedTuples.isEmpty()) {
            return Collections.emptyList();
        }

        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        long currentRank = 1;

        for (ZSetOperations.TypedTuple<String> tuple : typedTuples) {
            String playerId = tuple.getValue();
            Double score = tuple.getScore();

            LeaderboardEntry entry = LeaderboardEntry.builder()
                    .playerId(playerId)
                    .playerName("Player " + playerId)
                    .score(score != null ? score : 0.0)
                    .rank(currentRank++)
                    .season(season)
                    .leaderboardType(type)
                    .build();

            leaderboard.add(entry);
        }

        return leaderboard;
    }

    /**
     * 3. Thiết lập thời gian hết hạn (TTL) cho Key mùa giải (EXPIRE)
     */
    @Override
    public boolean setSeasonTTL(String type, String season, long timeoutInDays) {
        String key = buildKey(type, season);
        Boolean result = redisTemplate.expire(key, Duration.ofDays(timeoutInDays));
        log.info("EXPIRE: Set TTL for key {} to {} days. Success: {}", key, timeoutInDays, result);
        return Boolean.TRUE.equals(result);
    }

    /**
     * Lấy thời gian hết hạn còn lại (TTL) của Key tính theo giây
     */
    @Override
    public Long getSeasonTTL(String type, String season) {
        String key = buildKey(type, season);
        Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        log.debug("TTL: Remaining lifetime for key {}: {} seconds", key, ttl);
        return ttl;
    }

    // --- Legacy / Convenience Interface Implementations ---

    @Override
    public List<LeaderboardEntry> getTopBossKill(String season, int top) {
        return getTopPlayers("boss", season, top);
    }

    @Override
    public List<LeaderboardEntry> getTopTopUp(String season, int top) {
        return getTopPlayers("recharge", season, top);
    }

    @Override
    public Long getPlayerBossKillRank(String playerId, String season) {
        return getPlayerRank("boss", season, playerId);
    }

    @Override
    public Long getPlayerTopUpRank(String playerId, String season) {
        return getPlayerRank("recharge", season, playerId);
    }

    @Override
    public boolean resetSeason(String season) {
        String bossKey = buildKey("boss", season);
        String rechargeKey = buildKey("recharge", season);
        Boolean b1 = redisTemplate.delete(bossKey);
        Boolean b2 = redisTemplate.delete(rechargeKey);
        return Boolean.TRUE.equals(b1) || Boolean.TRUE.equals(b2);
    }

    @Override
    public boolean isDatabaseAvailable() {
        if (redisTemplate.getConnectionFactory() == null) {
            return false;
        }
        try (RedisConnection connection = redisTemplate.getConnectionFactory().getConnection()) {
            return "PONG".equalsIgnoreCase(connection.ping());
        } catch (Exception e) {
            log.warn("Redis ping failed: {}", e.getMessage());
            return false;
        }
    }
}
