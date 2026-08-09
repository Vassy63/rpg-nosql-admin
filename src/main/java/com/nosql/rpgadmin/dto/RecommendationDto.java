package com.nosql.rpgadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO cho gợi ý bạn bè hoặc guild từ Neo4j.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationDto {

    private String targetId;      // playerId hoặc guildId
    private String targetName;    // tên người chơi hoặc tên guild
    private String className;     // tên class
    private Double score;         // điểm phù hợp (0-10)
    private String reason;        // lý do gợi ý
    private String type;          // "PLAYER" hoặc "GUILD"

    // Helper alias methods for legacy callers
    public String getMa() { return targetId; }
    public String getTen() { return targetName; }
    public Double getDiemPhuHop() { return score; }
    public String getLyDoGoiY() { return reason; }
    public String getLoai() { return type; }
}

