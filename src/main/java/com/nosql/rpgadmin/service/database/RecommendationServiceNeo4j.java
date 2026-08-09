package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.dto.RecommendationDto;
import com.nosql.rpgadmin.dto.neo4j.SameClassRecommendationRow;
import com.nosql.rpgadmin.repository.neo4j.Neo4jPlayerRepository;
import com.nosql.rpgadmin.service.port.RecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Primary
@Profile("docker")
@Slf4j
@RequiredArgsConstructor
public class RecommendationServiceNeo4j implements RecommendationService {

    private final Neo4jPlayerRepository neo4jPlayerRepository;
    private final Neo4jClient neo4jClient;

    @Override
    public List<RecommendationDto> recommendFriends(String playerId) {
        if (playerId == null || playerId.trim().isEmpty()) {
            return Collections.emptyList();
        }

        try {
            List<SameClassRecommendationRow> rows = neo4jPlayerRepository.findSameClassRecommendations(playerId, 10);
            List<RecommendationDto> dtos = new ArrayList<>();
            for (SameClassRecommendationRow row : rows) {
                String sharedClassesText = String.join(", ", row.getSharedClasses());
                dtos.add(RecommendationDto.builder()
                        .ma(row.getPlayerId())
                        .ten(row.getCharacterName() != null ? row.getCharacterName() : "Unknown Character")
                        .diemPhuHop(row.getSharedClassCount() != null ? row.getSharedClassCount().doubleValue() : 0.0)
                        .lyDoGoiY("Cùng class " + sharedClassesText)
                        .loai("PLAYER")
                        .build());
            }
            return dtos;
        } catch (Exception e) {
            log.error("Lỗi khi lấy gợi ý bạn bè cho player {}", playerId, e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<RecommendationDto> recommendGuilds(String playerId) {
        // Not implemented in this phase
        return Collections.emptyList();
    }

    @Override
    public boolean isDatabaseAvailable() {
        try {
            neo4jClient.query("RETURN 1").fetch().one();
            return true;
        } catch (Exception e) {
            log.warn("Neo4j is not available: {}", e.getMessage());
            return false;
        }
    }
}
