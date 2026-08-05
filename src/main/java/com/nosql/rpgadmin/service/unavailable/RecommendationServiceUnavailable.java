package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.dto.RecommendationDto;
import com.nosql.rpgadmin.service.port.RecommendationService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * Implementation cho profile UI. Không kết nối Neo4j.
 */
@Service
@Profile("ui")
public class RecommendationServiceUnavailable implements RecommendationService {

    @Override
    public List<RecommendationDto> recommendFriends(String playerId) {
        return Collections.emptyList();
    }

    @Override
    public List<RecommendationDto> recommendGuilds(String playerId) {
        return Collections.emptyList();
    }

    @Override
    public boolean isDatabaseAvailable() {
        return false;
    }
}
