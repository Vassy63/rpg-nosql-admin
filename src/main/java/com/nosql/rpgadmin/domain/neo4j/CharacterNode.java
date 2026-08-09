package com.nosql.rpgadmin.domain.neo4j;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

@Node("Character")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CharacterNode {
    @Id
    private String characterId;

    private String name;

    @Relationship(type = "HAS_CLASS", direction = Relationship.Direction.OUTGOING)
    private ClassNode characterClass;
}
