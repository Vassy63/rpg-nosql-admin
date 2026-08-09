package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.dto.RecommendationDto;
import com.nosql.rpgadmin.dto.neo4j.SameClassRecommendationRow;
import com.nosql.rpgadmin.repository.neo4j.Neo4jPlayerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.neo4j.core.Neo4jClient;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceNeo4jTest {

    @Mock
    private Neo4jPlayerRepository neo4jPlayerRepository;

    @Mock
    private Neo4jClient neo4jClient;

    @InjectMocks
    private RecommendationServiceNeo4j recommendationService;

    @Test
    void testRecommendFriends_Success() {
        SameClassRecommendationRow row1 = new SameClassRecommendationRow() {
            @Override
            public String getPlayerId() { return "player2"; }
            @Override
            public String getCharacterName() { return "Char2"; }
            @Override
            public List<String> getSharedClasses() {
                return List.of("Warrior");
            }
            @Override
            public Long getSharedClassCount() { return 1L; }
        };

        when(neo4jPlayerRepository.findSameClassRecommendations(eq("player1"), anyInt()))
                .thenReturn(Collections.singletonList(row1));

        List<RecommendationDto> result = recommendationService.recommendFriends("player1");
        
        assertEquals(1, result.size());
        assertEquals("player2", result.get(0).getMa());
        assertEquals("Char2", result.get(0).getTen());
        assertEquals(1.0, result.get(0).getDiemPhuHop());
        assertEquals("Cùng class Warrior", result.get(0).getLyDoGoiY());
        assertEquals("PLAYER", result.get(0).getLoai());
    }

    @Test
    void testRecommendFriends_EmptyList() {
        when(neo4jPlayerRepository.findSameClassRecommendations(eq("player1"), anyInt()))
                .thenReturn(Collections.emptyList());

        List<RecommendationDto> result = recommendationService.recommendFriends("player1");
        
        assertTrue(result.isEmpty());
    }

    @Test
    void testRecommendFriends_NullPlayerId() {
        List<RecommendationDto> result = recommendationService.recommendFriends(null);
        assertTrue(result.isEmpty());
        verifyNoInteractions(neo4jPlayerRepository);
    }

    @Test
    void testRecommendGuilds() {
        List<RecommendationDto> result = recommendationService.recommendGuilds("player1");
        assertTrue(result.isEmpty()); // Not implemented in this phase
    }
}
