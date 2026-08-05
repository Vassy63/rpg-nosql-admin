package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.service.port.SocialGraphService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controller cho bạn bè và guild (Neo4j).
 */
@Controller
@RequestMapping("/admin/social")
public class SocialController {

    private final SocialGraphService socialGraphService;

    public SocialController(SocialGraphService socialGraphService) {
        this.socialGraphService = socialGraphService;
    }

    @GetMapping
    public String social(Model model,
                         @RequestParam(required = false) String playerId) {
        model.addAttribute("players", socialGraphService.findAllPlayers());
        model.addAttribute("dbAvailable", socialGraphService.isDatabaseAvailable());
        model.addAttribute("selectedPlayerId", playerId);

        if (playerId != null && !playerId.isEmpty()) {
            model.addAttribute("selectedPlayer",
                    socialGraphService.findPlayerById(playerId).orElse(null));
            model.addAttribute("friends",
                    socialGraphService.findFriends(playerId));
            model.addAttribute("guild",
                    socialGraphService.findGuildByPlayer(playerId).orElse(null));
            model.addAttribute("playedWith",
                    socialGraphService.findPlayedWith(playerId));
        }

        model.addAttribute("pageTitle", "Bạn bè và Guild");
        model.addAttribute("activePage", "social");
        return "social/index";
    }
}
