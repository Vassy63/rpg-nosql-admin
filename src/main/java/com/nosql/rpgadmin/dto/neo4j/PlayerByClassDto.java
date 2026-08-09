package com.nosql.rpgadmin.dto.neo4j;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerByClassDto {
    private String playerId;
    private String characterId;
    private String characterName;
    private String classId;
    private String className;
}
