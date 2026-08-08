package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.domain.redis.LeaderboardEntry;

import java.util.List;

/**
 * Interface service cho bảng xếp hạng Redis sử dụng Sorted Set (ZSET).
 */
public interface LeaderboardService {

    /**
     * Cộng dồn điểm nhanh cho người chơi (Sử dụng ZINCRBY)
     */
    void updatePlayerScore(String type, String season, String playerId, double scoreDelta);

    /**
     * Đặt/Ghi đè điểm số trực tiếp cho người chơi (Sử dụng ZADD)
     */
    void setPlayerScore(String type, String season, String playerId, double score);

    /**
     * Lấy điểm số hiện tại của một người chơi (Sử dụng ZSCORE)
     */
    Double getPlayerScore(String type, String season, String playerId);

    /**
     * Tra cứu thứ hạng chính xác của người chơi (Sử dụng ZREVRANK, 1-indexed)
     */
    Long getPlayerRank(String type, String season, String playerId);

    /**
     * Lấy danh sách Top N người chơi có điểm cao nhất (Sử dụng ZREVRANGE)
     */
    List<LeaderboardEntry> getTopPlayers(String type, String season, int top);

    /**
     * Đặt thời gian hết hạn (TTL) cho Key mùa giải (Sử dụng EXPIRE)
     * @param timeoutInDays Thời gian hết hạn tính bằng số ngày
     */
    boolean setSeasonTTL(String type, String season, long timeoutInDays);

    /**
     * Lấy thời gian hết hạn còn lại (TTL) của Key mùa giải (tính theo giây)
     */
    Long getSeasonTTL(String type, String season);

    // --- Legacy / Companion Methods ---

    List<LeaderboardEntry> getTopBossKill(String season, int top);

    List<LeaderboardEntry> getTopTopUp(String season, int top);

    Long getPlayerBossKillRank(String playerId, String season);

    Long getPlayerTopUpRank(String playerId, String season);

    boolean resetSeason(String season);

    boolean isDatabaseAvailable();
}

