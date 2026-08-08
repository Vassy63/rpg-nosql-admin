package com.nosql.rpgadmin.service;

import com.nosql.rpgadmin.domain.cassandra.PlayerActivityLog;
import com.nosql.rpgadmin.repository.cassandra.PlayerActivityLogRepository;
import com.nosql.rpgadmin.service.port.PlayerActivityLogService;
import org.springframework.context.annotation.Profile;
import org.springframework.data.cassandra.core.CassandraTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Profile("docker")
public class PlayerActivityLogServiceCassandra implements PlayerActivityLogService {

    private final PlayerActivityLogRepository repository;
    private final CassandraTemplate cassandraTemplate;

    public PlayerActivityLogServiceCassandra(PlayerActivityLogRepository repository, CassandraTemplate cassandraTemplate) {
        this.repository = repository;
        this.cassandraTemplate = cassandraTemplate;
    }

    @Override
    public List<PlayerActivityLog> findByPlayerIdAndDate(String playerId, LocalDate date) {
        if (playerId == null || playerId.isEmpty() || date == null) {
            return Collections.emptyList();
        }
        return repository.findByPlayerIdAndActivityDate(playerId, date);
    }

    @Override
    public boolean isDatabaseAvailable() {
        try {
            cassandraTemplate.getCqlOperations().execute("SELECT release_version FROM system.local");
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
