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
 * Domain model for character class nodes in Neo4j.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Node("Class")
public class ClassNode {

    @Id
    private String classId;
    private String className;
    private String description;

    @Builder.Default
    @Relationship(type = "HAS_CLASS", direction = Relationship.Direction.INCOMING)
    private Set<PlayerNode> players = new HashSet<>();
}
