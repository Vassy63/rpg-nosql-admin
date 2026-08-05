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

    boolean resetSeason(String season);

    boolean isDatabaseAvailable();
}
