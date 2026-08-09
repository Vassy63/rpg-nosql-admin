package com.nosql.rpgadmin.repository.neo4j;

import com.nosql.rpgadmin.domain.neo4j.GuildNode;
import org.springframework.context.annotation.Profile;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("docker")
public interface GuildNodeRepository extends Neo4jRepository<GuildNode, String> {

    Optional<GuildNode> findByGuildId(String guildId);

    /**
     * Tìm các guild mà người chơi cùng Class đang tham gia (nhưng mình chưa tham gia).
     * Dùng truy vấn đồ thị: (me)-[:HAS_CLASS]->(c)<-[:HAS_CLASS]-(other)-[:IN_GUILD]->(g)
     * WHERE NOT (me)-[:IN_GUILD]->(g)
     */
    @Query("MATCH (me:Player {playerId: $playerId})-[:HAS_CLASS]->(c:Class) " +
           "MATCH (other:Player)-[:HAS_CLASS]->(c) " +
           "WHERE other.playerId <> me.playerId " +
           "MATCH (other)-[:IN_GUILD]->(g:Guild) " +
           "WHERE NOT (me)-[:IN_GUILD]->(g) " +
           "RETURN DISTINCT g " +
           "LIMIT $limit")
    List<GuildNode> findGuildRecommendationsByClass(@Param("playerId") String playerId, @Param("limit") int limit);
}
