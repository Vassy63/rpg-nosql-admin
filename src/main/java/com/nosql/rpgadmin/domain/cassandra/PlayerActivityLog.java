package com.nosql.rpgadmin.domain.cassandra;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

/**
 * Domain model cho bảng player_activity_by_day trong Cassandra.
 * Partition key: playerId + activityDate
 * Clustering key: activityTime
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerActivityLog {

    private String playerId;
    private LocalDate activityDate;
    private LocalTime activityTime;
    private String actionType; // LOGIN | LOGOUT | PURCHASE_ITEM | RECEIVE_REWARD | COMPLETE_QUEST | LEVEL_UP | EQUIP_ITEM | UNEQUIP_ITEM
    private String description;
    private Map<String, String> metadata;
}
