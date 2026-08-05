package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.domain.neo4j.GuildNode;
import com.nosql.rpgadmin.domain.neo4j.PlayerNode;
import com.nosql.rpgadmin.service.port.SocialGraphService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Implementation cho profile UI. Không kết nối Neo4j.
 */
@Service
@Profile("ui")
public class SocialGraphServiceUnavailable implements SocialGraphService {

    @Override
    public List<PlayerNode> findAllPlayers() {
        return Collections.emptyList();
    }

    @Override
    public Optional<PlayerNode> findPlayerById(String playerId) {
        return Optional.empty();
    }

    @Override
    public List<PlayerNode> findFriends(String playerId) {
        return Collections.emptyList();
    }

    @Override
    public Optional<GuildNode> findGuildByPlayer(String playerId) {
        return Optional.empty();
    }

    @Override
    public List<PlayerNode> findGuildMembers(String guildId) {
        return Collections.emptyList();
    }

    @Override
    public List<PlayerNode> findPlayedWith(String playerId) {
        return Collections.emptyList();
    }

    @Override
    public boolean isDatabaseAvailable() {
        return false;
    }
}
