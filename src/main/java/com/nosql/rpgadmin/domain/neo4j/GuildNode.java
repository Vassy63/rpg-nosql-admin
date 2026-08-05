package com.nosql.rpgadmin.domain.neo4j;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Domain model cho Node Guild trong Neo4j.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuildNode {

    private String guildId;
    private String guildName;
    private List<String> memberIds;
    private String leaderPlayerId;
}
