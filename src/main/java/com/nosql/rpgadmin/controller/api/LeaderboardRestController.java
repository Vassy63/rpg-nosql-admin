package com.nosql.rpgadmin.controller.api;

import com.nosql.rpgadmin.domain.redis.LeaderboardEntry;
import com.nosql.rpgadmin.dto.ScoreUpdateRequest;
import com.nosql.rpgadmin.dto.SetTTLRequest;
import com.nosql.rpgadmin.service.port.LeaderboardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller cung cấp các Chức năng API Bắt buộc cho Redis Leaderboard (ZSET):
 * 1. Cập nhật/Cộng dồn điểm nhanh cho người chơi (ZADD / ZINCRBY)
 * 2. Lấy danh sách Top N người chơi điểm cao nhất (ZREVRANGE)
 * 3. Tra cứu thứ hạng chính xác của một người chơi (ZREVRANK)
 * 4. Tra cứu điểm số hiện tại của người chơi (ZSCORE)
 * 5. Thiết lập & Kiểm tra TTL thời gian hết hạn Key mùa giải (EXPIRE)
 * 6. Reset mùa giải - xóa toàn bộ dữ liệu xếp hạng (DEL)
 */
@RestController
@RequestMapping("/api/v1/leaderboard")
@RequiredArgsConstructor
public class LeaderboardRestController {

    private final LeaderboardService leaderboardService;

    /**
     * 1. API Cập nhật / Cộng dồn điểm nhanh cho người chơi (ZADD / ZINCRBY)
     * POST /api/v1/leaderboard/score
     */
    @PostMapping("/score")
    public ResponseEntity<Map<String, Object>> updateScore(@Valid @RequestBody ScoreUpdateRequest request) {
        if (request.isIncrement()) {
            leaderboardService.updatePlayerScore(
                    request.getType(), request.getSeason(), request.getPlayerId(), request.getScore());
        } else {
            leaderboardService.setPlayerScore(
                    request.getType(), request.getSeason(), request.getPlayerId(), request.getScore());
        }

        Double currentScore = leaderboardService.getPlayerScore(
                request.getType(), request.getSeason(), request.getPlayerId());
        Long currentRank = leaderboardService.getPlayerRank(
                request.getType(), request.getSeason(), request.getPlayerId());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", request.isIncrement() ? "Cộng dồn điểm thành công" : "Cập nhật điểm thành công");
        response.put("type", request.getType());
        response.put("season", request.getSeason());
        response.put("playerId", request.getPlayerId());
        response.put("currentScore", currentScore);
        response.put("currentRank", currentRank);

        return ResponseEntity.ok(response);
    }

    /**
     * 2. API Lấy danh sách Top N người chơi có điểm cao nhất (ZREVRANGE)
     * GET /api/v1/leaderboard/top?type=boss&season=season_1&top=10
     */
    @GetMapping("/top")
    public ResponseEntity<Map<String, Object>> getTopPlayers(
            @RequestParam(defaultValue = "boss") String type,
            @RequestParam(defaultValue = "season_1") String season,
            @RequestParam(defaultValue = "10") int top) {

        List<LeaderboardEntry> leaderboard = leaderboardService.getTopPlayers(type, season, top);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("type", type);
        response.put("season", season);
        response.put("total", leaderboard.size());
        response.put("data", leaderboard);

        return ResponseEntity.ok(response);
    }

    /**
     * 3. API Tra cứu thứ hạng chính xác của một người chơi (ZREVRANK)
     * GET /api/v1/leaderboard/rank?type=boss&season=season_1&playerId=player_100
     */
    @GetMapping("/rank")
    public ResponseEntity<Map<String, Object>> getPlayerRank(
            @RequestParam(defaultValue = "boss") String type,
            @RequestParam(defaultValue = "season_1") String season,
            @RequestParam(required = true) String playerId) {

        Long rank = leaderboardService.getPlayerRank(type, season, playerId);
        Double score = leaderboardService.getPlayerScore(type, season, playerId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("type", type);
        response.put("season", season);
        response.put("playerId", playerId);
        response.put("rank", rank); // 1-indexed (Hạng 1, Hạng 2...)
        response.put("score", score);
        response.put("existsInLeaderboard", rank != null);

        return ResponseEntity.ok(response);
    }

    /**
     * 4. API Tra cứu điểm số hiện tại của người chơi (ZSCORE)
     * GET /api/v1/leaderboard/score?type=boss&season=season_1&playerId=player_100
     */
    @GetMapping("/score")
    public ResponseEntity<Map<String, Object>> getPlayerScore(
            @RequestParam(defaultValue = "boss") String type,
            @RequestParam(defaultValue = "season_1") String season,
            @RequestParam(required = true) String playerId) {

        Double score = leaderboardService.getPlayerScore(type, season, playerId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("type", type);
        response.put("season", season);
        response.put("playerId", playerId);
        response.put("score", score != null ? score : 0.0);
        response.put("existsInLeaderboard", score != null);

        return ResponseEntity.ok(response);
    }

    /**
     * 5a. API Đặt thời gian hết hạn (TTL) cho Key mùa giải (EXPIRE)
     * POST /api/v1/leaderboard/ttl
     */
    @PostMapping("/ttl")
    public ResponseEntity<Map<String, Object>> setTTL(@Valid @RequestBody SetTTLRequest request) {
        boolean success = leaderboardService.setSeasonTTL(
                request.getType(), request.getSeason(), request.getTimeoutInDays());
        Long remainingTtl = leaderboardService.getSeasonTTL(request.getType(), request.getSeason());

        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("message", success ? "Cài đặt TTL mùa giải thành công" : "Cài đặt TTL thất bại");
        response.put("type", request.getType());
        response.put("season", request.getSeason());
        response.put("timeoutInDays", request.getTimeoutInDays());
        response.put("remainingSeconds", remainingTtl);

        return ResponseEntity.ok(response);
    }

    /**
     * 5b. API Lấy thời gian hết hạn còn lại (TTL) của Key mùa giải (tính theo giây)
     * GET /api/v1/leaderboard/ttl?type=boss&season=season_1
     */
    @GetMapping("/ttl")
    public ResponseEntity<Map<String, Object>> getTTL(
            @RequestParam(defaultValue = "boss") String type,
            @RequestParam(defaultValue = "season_1") String season) {

        Long remainingTtl = leaderboardService.getSeasonTTL(type, season);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("type", type);
        response.put("season", season);
        response.put("remainingSeconds", remainingTtl);

        return ResponseEntity.ok(response);
    }

    /**
     * 6. API Reset mùa giải - xóa toàn bộ dữ liệu xếp hạng (DEL)
     * DELETE /api/v1/leaderboard/reset?season=season_1
     */
    @DeleteMapping("/reset")
    public ResponseEntity<Map<String, Object>> resetSeason(
            @RequestParam(defaultValue = "season_1") String season) {

        boolean success = leaderboardService.resetSeason(season);

        Map<String, Object> response = new HashMap<>();
        response.put("success", success);
        response.put("season", season);
        response.put("message", success
                ? "Reset mùa giải '" + season + "' thành công. Toàn bộ dữ liệu bảng xếp hạng đã bị xóa."
                : "Không tìm thấy dữ liệu mùa giải '" + season + "' để xóa (key không tồn tại).");

        return ResponseEntity.ok(response);
    }
}
