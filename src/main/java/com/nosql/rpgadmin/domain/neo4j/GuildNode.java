package com.nosql.rpgadmin.domain.neo4j;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.util.HashSet;
import java.util.Set;

/**
 * Domain model cho Node Guild trong Neo4j.
 * Relationships: IN_GUILD (Player → Guild)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Node("Guild")
public class GuildNode {

    @Id
    private String guildId;
    private String guildName;
    private String leaderPlayerId;

    @Builder.Default
    @Relationship(type = "IN_GUILD", direction = Relationship.Direction.INCOMING)
    private Set<PlayerNode> members = new HashSet<>();
}
