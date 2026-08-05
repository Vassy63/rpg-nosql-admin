package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.service.port.LeaderboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller cho bảng xếp hạng Redis.
 */
@Controller
@RequestMapping("/admin/leaderboard")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @GetMapping
    public String leaderboard(Model model,
                              @RequestParam(defaultValue = "current") String season) {
        model.addAttribute("bossKillRanking", leaderboardService.getTopBossKill(season, 20));
        model.addAttribute("topUpRanking", leaderboardService.getTopTopUp(season, 20));
        model.addAttribute("dbAvailable", leaderboardService.isDatabaseAvailable());
        model.addAttribute("season", season);
        model.addAttribute("pageTitle", "Bảng xếp hạng");
        model.addAttribute("activePage", "leaderboard");
        return "leaderboard/index";
    }
}
