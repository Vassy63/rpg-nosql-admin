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

    private String ma; // playerId hoặc guildId
    private String ten; // tên người chơi hoặc tên guild
    private Double diemPhuHop;
    private String lyDoGoiY;
    private String loai; // PLAYER | GUILD
}
