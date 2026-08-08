package com.nosql.rpgadmin.repository.cassandra;

import com.nosql.rpgadmin.domain.cassandra.PlayerActivityLog;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PlayerActivityLogRepository extends CassandraRepository<PlayerActivityLog, String> {

    @Query("SELECT * FROM player_activity_by_day WHERE player_id = ?0 AND activity_date = ?1 ORDER BY event_time DESC")
    List<PlayerActivityLog> findByPlayerIdAndActivityDate(String playerId, LocalDate activityDate);

    @Query("SELECT * FROM player_activity_by_day WHERE player_id = ?0 AND activity_date = ?1 ORDER BY event_time DESC LIMIT ?2")
    List<PlayerActivityLog> findByPlayerIdAndActivityDateWithLimit(String playerId, LocalDate activityDate, int limit);
}
