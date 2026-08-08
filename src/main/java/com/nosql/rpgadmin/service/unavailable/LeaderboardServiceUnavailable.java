package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.domain.redis.LeaderboardEntry;
import com.nosql.rpgadmin.service.port.LeaderboardService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * Implementation cho profile UI. Không kết nối Redis.
 */
@Service
@Profile("ui")
public class LeaderboardServiceUnavailable implements LeaderboardService {

    @Override
    public void updatePlayerScore(String type, String season, String playerId, double scoreDelta) {
        // No-op khi Redis không khả dụng
    }

    @Override
    public void setPlayerScore(String type, String season, String playerId, double score) {
        // No-op khi Redis không khả dụng
    }

    @Override
    public Double getPlayerScore(String type, String season, String playerId) {
        return null;
    }

    @Override
    public Long getPlayerRank(String type, String season, String playerId) {
        return null;
    }

    @Override
    public List<LeaderboardEntry> getTopPlayers(String type, String season, int top) {
        return Collections.emptyList();
    }

    @Override
    public boolean setSeasonTTL(String type, String season, long timeoutInDays) {
        return false;
    }

    @Override
    public Long getSeasonTTL(String type, String season) {
        return -1L;
    }

    @Override
    public List<LeaderboardEntry> getTopBossKill(String season, int top) {
        return Collections.emptyList();
    }

    @Override
    public List<LeaderboardEntry> getTopTopUp(String season, int top) {
        return Collections.emptyList();
    }

    @Override
    public Long getPlayerBossKillRank(String playerId, String season) {
        return null;
    }

    @Override
    public Long getPlayerTopUpRank(String playerId, String season) {
        return null;
    }

    @Override
    public boolean resetSeason(String season) {
        return false;
    }

    @Override
    public boolean isDatabaseAvailable() {
        return false;
    }
}

