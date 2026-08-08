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
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate activityDate,
                       @RequestParam(required = false) String actionType) {
        List<PlayerActivityLog> logs = null;
        String errorMessage = null;

        if (playerId != null && !playerId.isEmpty() && activityDate != null) {
            logs = playerActivityLogService.findByPlayerIdAndDate(playerId, activityDate);
        } else if (playerId != null && !playerId.isEmpty()) {
            errorMessage = "Vui lòng chọn Ngày để tra cứu (Cassandra yêu cầu Partition Key).";
        }

        // Application-side filtering for actionType
        if (logs != null && actionType != null && !actionType.isEmpty()) {
            logs = logs.stream()
                    .filter(log -> actionType.equals(log.getActionType()))
                    .toList();
        }

        if (logs == null) {
            logs = java.util.Collections.emptyList();
        }

        if (errorMessage != null) {
            model.addAttribute("errorMessage", errorMessage);
        }
        model.addAttribute("logs", logs);
        model.addAttribute("dbAvailable", playerActivityLogService.isDatabaseAvailable());
        model.addAttribute("playerId", playerId);
        model.addAttribute("activityDate", activityDate);
        model.addAttribute("actionType", actionType);
        model.addAttribute("pageTitle", "Log Hoạt động");
        model.addAttribute("activePage", "logs");
        return "logs/index";
    }
}
