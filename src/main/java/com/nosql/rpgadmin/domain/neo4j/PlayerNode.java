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
 * Domain model cho Node Player trong Neo4j.
 * Relationships: FRIEND_WITH, HAS_CLASS, IN_GUILD
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Node("Player")
public class PlayerNode {

    @Id
    private String playerId;
    private String playerName;
    private Integer level;
    private String maClass;

    @Relationship(type = "HAS_CLASS", direction = Relationship.Direction.OUTGOING)
    private ClassNode characterClass;

    @Builder.Default
    @Relationship(type = "FRIEND_WITH", direction = Relationship.Direction.OUTGOING)
    private Set<PlayerNode> friends = new HashSet<>();

    @Relationship(type = "IN_GUILD", direction = Relationship.Direction.OUTGOING)
    private GuildNode guild;
}
