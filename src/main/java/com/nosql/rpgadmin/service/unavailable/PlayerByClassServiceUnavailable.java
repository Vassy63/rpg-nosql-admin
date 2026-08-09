package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.dto.neo4j.PlayerByClassDto;
import com.nosql.rpgadmin.service.port.PlayerByClassService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@ConditionalOnProperty(name = "app.database.neo4j.enabled", havingValue = "false", matchIfMissing = true)
public class PlayerByClassServiceUnavailable implements PlayerByClassService {
    @Override
    public List<PlayerByClassDto> findPlayersByClass(String classId) {
        return List.of();
    }
}
