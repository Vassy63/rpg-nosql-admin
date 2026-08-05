package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.RecommendationDto;

import java.util.List;

/**
 * Interface service cho gợi ý bạn bè và guild từ Neo4j.
 */
public interface RecommendationService {

    List<RecommendationDto> recommendFriends(String playerId);

    List<RecommendationDto> recommendGuilds(String playerId);

    boolean isDatabaseAvailable();
}
