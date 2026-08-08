package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.domain.cassandra.PlayerActivityLog;

import java.time.LocalDate;
import java.util.List;

/**
 * Interface service cho log hoạt động người chơi trên Cassandra.
 */
public interface PlayerActivityLogService {

    List<PlayerActivityLog> findByPlayerIdAndDate(String playerId, LocalDate date);

    boolean isDatabaseAvailable();
}
