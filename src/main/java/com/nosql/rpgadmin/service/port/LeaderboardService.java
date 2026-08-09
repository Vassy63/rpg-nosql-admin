package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.domain.redis.LeaderboardEntry;

import java.util.List;

/**
 * Interface service cho bảng xếp hạng Redis.
 */
public interface LeaderboardService {

    List<LeaderboardEntry> getTopBossKill(String season, int top);

    List<LeaderboardEntry> getTopTopUp(String season, int top);

    Long getPlayerBossKillRank(String playerId, String season);

    Long getPlayerTopUpRank(String playerId, String season);

    void updatePlayerScore(String type, String season, String playerId, double scoreDelta);

    void setPlayerScore(String type, String season, String playerId, double score);

    Double getPlayerScore(String type, String season, String playerId);

    Long getPlayerRank(String type, String season, String playerId);

    List<LeaderboardEntry> getTopPlayers(String type, String season, int top);

    boolean setSeasonTTL(String type, String season, long timeoutInDays);

    Long getSeasonTTL(String type, String season);

    boolean resetSeason(String season);

    boolean isDatabaseAvailable();
}
