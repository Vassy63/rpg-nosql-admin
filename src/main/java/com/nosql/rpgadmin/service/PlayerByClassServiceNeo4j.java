package com.nosql.rpgadmin.service;

import com.nosql.rpgadmin.dto.neo4j.PlayerByClassDto;
import com.nosql.rpgadmin.repository.neo4j.Neo4jPlayerRepository;
import com.nosql.rpgadmin.service.port.PlayerByClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.database.neo4j.enabled", havingValue = "true")
public class PlayerByClassServiceNeo4j implements PlayerByClassService {

    private final Neo4jPlayerRepository neo4jPlayerRepository;

    @Override
    public List<PlayerByClassDto> findPlayersByClass(String classId) {
        if (classId == null || classId.trim().isEmpty()) {
            return List.of();
        }
        return neo4jPlayerRepository.findPlayersByClassId(classId);
    }
}
