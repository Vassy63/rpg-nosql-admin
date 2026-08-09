package com.nosql.rpgadmin.domain.neo4j;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.util.List;

@Node("Player")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerNode {
    @Id
    private String playerId;

    @Relationship(type = "OWNS", direction = Relationship.Direction.OUTGOING)
    private List<CharacterNode> characters;
}
