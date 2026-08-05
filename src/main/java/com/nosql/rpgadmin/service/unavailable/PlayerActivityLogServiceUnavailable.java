package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.domain.cassandra.PlayerActivityLog;
import com.nosql.rpgadmin.service.port.PlayerActivityLogService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Implementation cho profile UI. Không kết nối Cassandra.
 */
@Service
@Profile("ui")
public class PlayerActivityLogServiceUnavailable implements PlayerActivityLogService {

    @Override
    public List<PlayerActivityLog> findByPlayerIdAndDate(String playerId, LocalDate date) {
        return Collections.emptyList();
    }

    @Override
    public List<PlayerActivityLog> findByPlayerIdAndDateRange(String playerId,
                                                               LocalDate tuNgay, LocalDate denNgay) {
        return Collections.emptyList();
    }

    @Override
    public List<PlayerActivityLog> findByPlayerId(String playerId, int limit) {
        return Collections.emptyList();
    }

    @Override
    public boolean isDatabaseAvailable() {
        return false;
    }
}
