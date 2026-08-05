package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.service.port.RecommendationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controller cho gợi ý bạn bè/guild (Neo4j).
 */
@Controller
@RequestMapping("/admin/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping
    public String recommendations(Model model,
                                   @RequestParam(required = false) String playerId,
                                   @RequestParam(defaultValue = "friend") String tab) {
        model.addAttribute("dbAvailable", recommendationService.isDatabaseAvailable());
        model.addAttribute("selectedPlayerId", playerId);
        model.addAttribute("activeTab", tab);

        if (playerId != null && !playerId.isEmpty()) {
            model.addAttribute("friendRecommendations",
                    recommendationService.recommendFriends(playerId));
            model.addAttribute("guildRecommendations",
                    recommendationService.recommendGuilds(playerId));
        }

        model.addAttribute("pageTitle", "Gợi ý Bạn bè / Guild");
        model.addAttribute("activePage", "recommendations");
        return "recommendations/index";
    }
}
