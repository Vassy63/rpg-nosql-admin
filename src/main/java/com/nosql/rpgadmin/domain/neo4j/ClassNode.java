package com.nosql.rpgadmin.domain.neo4j;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Node("Class")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassNode {
    @Id
    private String classId;

    private String className;
}
