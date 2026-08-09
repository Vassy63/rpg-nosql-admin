package com.nosql.rpgadmin.repository.neo4j;

import com.nosql.rpgadmin.domain.neo4j.PlayerNode;
import org.springframework.context.annotation.Profile;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("docker")
public interface PlayerNodeRepository extends Neo4jRepository<PlayerNode, String> {

    Optional<PlayerNode> findByPlayerId(String playerId);

    @Query("MATCH (me:Player {playerId: $playerId})-[:HAS_CLASS]->(c:Class) " +
           "MATCH (other:Player)-[:HAS_CLASS]->(c) " +
           "WHERE other.playerId <> me.playerId " +
           "AND NOT (me)-[:FRIEND_WITH]-(other) " +
           "RETURN other ORDER BY abs(other.level - me.level) ASC LIMIT $limit")
    List<PlayerNode> findRecommendationsForPlayer(@Param("playerId") String playerId, @Param("limit") int limit);

    @Query("MATCH (me:Player {playerId: $playerId})-[:HAS_CLASS]->(c:Class) " +
           "MATCH (other:Player)-[:HAS_CLASS]->(c) " +
           "WHERE other.playerId <> me.playerId " +
           "RETURN other ORDER BY abs(other.level - me.level) ASC LIMIT $limit")
    List<PlayerNode> findRecommendationsIgnoringFriends(@Param("playerId") String playerId, @Param("limit") int limit);

    /**
     * Đếm số thành viên cùng Class trong một guild.
     */
    @Query("MATCH (me:Player {playerId: $playerId})-[:HAS_CLASS]->(c:Class) " +
           "MATCH (other:Player)-[:HAS_CLASS]->(c) " +
           "WHERE other.playerId <> me.playerId " +
           "AND (other)-[:IN_GUILD]->(:Guild {guildId: $guildId}) " +
           "RETURN count(other)")
    int countSameClassMembersInGuild(@Param("playerId") String playerId, @Param("guildId") String guildId);
}
