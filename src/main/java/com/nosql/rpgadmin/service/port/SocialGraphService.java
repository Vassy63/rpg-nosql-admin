package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.domain.neo4j.GuildNode;
import com.nosql.rpgadmin.domain.neo4j.PlayerNode;

import java.util.List;
import java.util.Optional;

/**
 * Interface service cho quan hệ bạn bè và guild trên Neo4j.
 */
public interface SocialGraphService {

    List<PlayerNode> findAllPlayers();

    Optional<PlayerNode> findPlayerById(String playerId);

    List<PlayerNode> findFriends(String playerId);

    Optional<GuildNode> findGuildByPlayer(String playerId);

    List<PlayerNode> findGuildMembers(String guildId);

    List<PlayerNode> findPlayedWith(String playerId);

    boolean isDatabaseAvailable();
}
