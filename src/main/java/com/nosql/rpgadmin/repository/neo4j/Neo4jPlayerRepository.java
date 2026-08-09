package com.nosql.rpgadmin.repository.neo4j;

import com.nosql.rpgadmin.domain.neo4j.PlayerNode;
import com.nosql.rpgadmin.dto.neo4j.PlayerByClassDto;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface Neo4jPlayerRepository extends Neo4jRepository<PlayerNode, String> {

    @Query("MATCH (p:Player)-[:OWNS]->(c:Character)-[:HAS_CLASS]->(cl:Class) " +
           "WHERE cl.classId = $classId " +
           "RETURN DISTINCT p.playerId AS playerId, " +
           "c.characterId AS characterId, " +
           "c.name AS characterName, " +
           "cl.classId AS classId, " +
           "cl.className AS className " +
           "ORDER BY p.playerId, c.characterId")
    List<PlayerByClassDto> findPlayersByClassId(@Param("classId") String classId);
}
