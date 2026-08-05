package com.nosql.rpgadmin.domain.redis;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Đại diện cho một entry trong bảng xếp hạng Redis.
 * Key pattern: leaderboard:boss_kill:{season} hoặc leaderboard:topup:{season}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaderboardEntry {

    private String playerId;
    private String playerName;
    private Double score;
    private Long rank;
    private String season;
    private String leaderboardType; // boss_kill | topup
}
