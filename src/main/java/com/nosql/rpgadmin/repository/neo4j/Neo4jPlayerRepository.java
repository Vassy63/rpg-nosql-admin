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

    @Query("MATCH (me:Player {playerId: $playerId})-[:OWNS]->(:Character)-[:HAS_CLASS]->(cl:Class) " +
           "MATCH (other:Player)-[:OWNS]->(otherChar:Character)-[:HAS_CLASS]->(cl) " +
           "WHERE other.playerId <> me.playerId " +
           "WITH other, collect(DISTINCT cl.className) AS sharedClasses, head(collect(DISTINCT otherChar.name)) AS characterName " +
           "RETURN other.playerId AS playerId, characterName AS characterName, " +
           "sharedClasses AS sharedClasses, size(sharedClasses) AS sharedClassCount " +
           "ORDER BY sharedClassCount DESC, playerId " +
           "LIMIT $limit")
    List<com.nosql.rpgadmin.dto.neo4j.SameClassRecommendationRow> findSameClassRecommendations(@Param("playerId") String playerId, @Param("limit") int limit);
}
