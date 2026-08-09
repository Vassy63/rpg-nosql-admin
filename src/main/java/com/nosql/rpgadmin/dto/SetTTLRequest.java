package com.nosql.rpgadmin.dto;

import lombok.Data;

@Data
public class SetTTLRequest {
    private String type;      // "boss" hoặc "recharge"
    private String season;    // "season_1", v.v.
    private long timeoutInDays;
}
