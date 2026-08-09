package com.nosql.rpgadmin.controller.api;

import com.nosql.rpgadmin.dto.RecommendationDto;
import com.nosql.rpgadmin.service.port.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API Controller cho gợi ý người chơi từ Neo4j.
 */
@RestController
@RequestMapping("/api/recommendations")
public class RecommendationRestController {

    private final RecommendationService recommendationService;

    public RecommendationRestController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    /**
     * API: GET /api/recommendations/{playerId}
     * Đề xuất người chơi cùng/tương đồng class.
     */
    @GetMapping("/{playerId}")
    public ResponseEntity<List<RecommendationDto>> getRecommendations(@PathVariable String playerId) {
        List<RecommendationDto> recommendations = recommendationService.recommendFriends(playerId);
        return ResponseEntity.ok(recommendations);
    }

    /**
     * API: GET /api/recommendations/{playerId}/guilds
     * Đề xuất guild phù hợp dựa trên quan hệ đồ thị Neo4j.
     */
    @GetMapping("/{playerId}/guilds")
    public ResponseEntity<List<RecommendationDto>> getGuildRecommendations(@PathVariable String playerId) {
        List<RecommendationDto> recommendations = recommendationService.recommendGuilds(playerId);
        return ResponseEntity.ok(recommendations);
    }
}
