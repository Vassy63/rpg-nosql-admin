package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.neo4j.PlayerByClassDto;

import java.util.List;

public interface PlayerByClassService {
    List<PlayerByClassDto> findPlayersByClass(String classId);
}
