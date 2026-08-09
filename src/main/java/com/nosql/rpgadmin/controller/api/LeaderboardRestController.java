package com.nosql.rpgadmin.controller.api;

import com.nosql.rpgadmin.domain.redis.LeaderboardEntry;
import com.nosql.rpgadmin.dto.ScoreUpdateRequest;
import com.nosql.rpgadmin.dto.SetTTLRequest;
import com.nosql.rpgadmin.service.port.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/leaderboard")
@RequiredArgsConstructor
public class LeaderboardRestController {

    private final LeaderboardService leaderboardService;

    @PostMapping("/score")
    public ResponseEntity<String> updateScore(@RequestBody ScoreUpdateRequest request) {
        if (request.isIncrement()) {
            leaderboardService.updatePlayerScore(
                    request.getType(), request.getSeason(), request.getPlayerId(), request.getScore());
            return ResponseEntity.ok("Score incremented successfully");
        } else {
            leaderboardService.setPlayerScore(
                    request.getType(), request.getSeason(), request.getPlayerId(), request.getScore());
            return ResponseEntity.ok("Score set successfully");
        }
    }

    @GetMapping("/score")
    public ResponseEntity<Double> getScore(
            @RequestParam String type,
            @RequestParam String season,
            @RequestParam String playerId) {
        Double score = leaderboardService.getPlayerScore(type, season, playerId);
        return ResponseEntity.ok(score);
    }

    @GetMapping("/rank")
    public ResponseEntity<Long> getRank(
            @RequestParam String type,
            @RequestParam String season,
            @RequestParam String playerId) {
        Long rank = leaderboardService.getPlayerRank(type, season, playerId);
        return ResponseEntity.ok(rank);
    }

    @GetMapping("/top")
    public ResponseEntity<List<LeaderboardEntry>> getTopPlayers(
            @RequestParam String type,
            @RequestParam String season,
            @RequestParam(defaultValue = "10") int top) {
        List<LeaderboardEntry> topPlayers = leaderboardService.getTopPlayers(type, season, top);
        return ResponseEntity.ok(topPlayers);
    }

    @PostMapping("/ttl")
    public ResponseEntity<String> setTTL(@RequestBody SetTTLRequest request) {
        boolean success = leaderboardService.setSeasonTTL(
                request.getType(), request.getSeason(), request.getTimeoutInDays());
        return success ? ResponseEntity.ok("TTL set successfully") 
                       : ResponseEntity.badRequest().body("Failed to set TTL");
    }

    @GetMapping("/ttl")
    public ResponseEntity<Long> getTTL(
            @RequestParam String type,
            @RequestParam String season) {
        Long ttl = leaderboardService.getSeasonTTL(type, season);
        return ResponseEntity.ok(ttl);
    }
}
