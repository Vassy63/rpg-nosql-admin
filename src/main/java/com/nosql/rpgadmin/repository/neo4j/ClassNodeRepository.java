package com.nosql.rpgadmin.repository.neo4j;

import com.nosql.rpgadmin.domain.neo4j.ClassNode;
import org.springframework.context.annotation.Profile;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@Profile("docker")
public interface ClassNodeRepository extends Neo4jRepository<ClassNode, String> {
    Optional<ClassNode> findByClassId(String classId);
}
