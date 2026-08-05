package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.domain.cassandra.PlayerActivityLog;
import com.nosql.rpgadmin.service.port.PlayerActivityLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller cho log hoạt động người chơi (Cassandra).
 */
@Controller
@RequestMapping("/admin/logs")
public class LogController {

    private final PlayerActivityLogService playerActivityLogService;

    public LogController(PlayerActivityLogService playerActivityLogService) {
        this.playerActivityLogService = playerActivityLogService;
    }

    @GetMapping
    public String logs(Model model,
                       @RequestParam(required = false) String playerId,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                       @RequestParam(required = false) String actionType) {
        List<PlayerActivityLog> logs;
        if (playerId != null && !playerId.isEmpty()) {
            if (tuNgay != null && denNgay != null) {
                logs = playerActivityLogService.findByPlayerIdAndDateRange(playerId, tuNgay, denNgay);
            } else if (tuNgay != null) {
                logs = playerActivityLogService.findByPlayerIdAndDate(playerId, tuNgay);
            } else {
                logs = playerActivityLogService.findByPlayerId(playerId, 100);
            }
        } else {
            logs = playerActivityLogService.findByPlayerId("", 0);
        }
        model.addAttribute("logs", logs);
        model.addAttribute("dbAvailable", playerActivityLogService.isDatabaseAvailable());
        model.addAttribute("playerId", playerId);
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("actionType", actionType);
        model.addAttribute("pageTitle", "Log Hoạt động");
        model.addAttribute("activePage", "logs");
        return "logs/index";
    }
}
