package com.nosql.rpgadmin.dto;

import lombok.Data;

@Data
public class ScoreUpdateRequest {
    private String type;      // "boss" hoặc "recharge"
    private String season;    // "season_1", v.v.
    private String playerId;
    private double score;
    private boolean increment; // true nếu muốn ZINCRBY, false nếu muốn ZADD
}
