package com.nosql.rpgadmin.domain.neo4j;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Domain model cho Node Player trong Neo4j.
 * Relationships: FRIEND_WITH, MEMBER_OF, PLAYED_WITH, PLAYS_CLASS
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerNode {

    private String playerId;
    private String playerName;
    private String maClass;
    private List<String> friendIds;
    private String guildId;
    private List<String> playedWithIds;
}
