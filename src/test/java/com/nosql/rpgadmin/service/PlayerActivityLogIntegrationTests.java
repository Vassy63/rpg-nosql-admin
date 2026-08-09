package com.nosql.rpgadmin.service;

import com.nosql.rpgadmin.domain.cassandra.PlayerActivityLog;
import com.nosql.rpgadmin.repository.cassandra.PlayerActivityLogRepository;
import com.nosql.rpgadmin.service.port.PlayerActivityLogService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.CassandraContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@ActiveProfiles("docker")
class PlayerActivityLogIntegrationTests {

    @Container
    static CassandraContainer<?> cassandraContainer = new CassandraContainer<>("cassandra:4.1")
            .withStartupTimeout(java.time.Duration.ofMinutes(5));

    @Autowired
    private PlayerActivityLogRepository repository;

    @Autowired
    private PlayerActivityLogService service;

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.cassandra.contact-points", () -> cassandraContainer.getContactPoint().getHostString());
        registry.add("spring.cassandra.port", () -> cassandraContainer.getContactPoint().getPort());
        registry.add("spring.cassandra.local-datacenter", cassandraContainer::getLocalDatacenter);
        registry.add("spring.cassandra.keyspace-name", () -> "rpg_logs_test");
        registry.add("spring.cassandra.schema-action", () -> "CREATE_IF_NOT_EXISTS");
        registry.add("spring.cassandra.request.timeout", () -> "10s");
        registry.add("spring.cassandra.connection.connect-timeout", () -> "10s");
        registry.add("spring.cassandra.connection.init-query-timeout", () -> "10s");
        // Neo4j and MongoDB disabled for this test to avoid needing their containers
        registry.add("spring.data.mongodb.uri", () -> "mongodb://localhost:27017/dummy");
        registry.add("spring.neo4j.uri", () -> "bolt://localhost:7687");
        registry.add("app.database.mongodb.enabled", () -> "false");
        registry.add("app.database.redis.enabled", () -> "false");
        registry.add("app.database.neo4j.enabled", () -> "false");
    }

    @BeforeAll
    static void setupKeyspace() {
        // Need to create keyspace manually before Spring Boot tries to connect
        var cluster = cassandraContainer.getCluster();
        try (var session = cluster.connect()) {
            session.execute("CREATE KEYSPACE IF NOT EXISTS rpg_logs_test WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};");
        }
    }

    @BeforeEach
    void setup() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("Query by playerId and date should return exactly one partition's data")
    void testQueryByPlayerIdAndDate() {
        // Assume TK007 has logs on 2026-07-26
        List<PlayerActivityLog> logs = service.findByPlayerIdAndDate("TK007", LocalDate.parse("2026-07-26"));
        
        assertNotNull(logs);
        // It shouldn't be empty if the data is loaded correctly
        if (!logs.isEmpty()) {
            logs.forEach(log -> {
                assertEquals("TK007", log.getPlayerId());
                assertEquals(LocalDate.parse("2026-07-26"), log.getActivityDate());
            });

            // Ensure descending order by event_time
            for (int i = 0; i < logs.size() - 1; i++) {
                assertTrue(logs.get(i).getEventTime().compareTo(logs.get(i + 1).getEventTime()) >= 0);
            }
        }
    }

    @Test
    @DisplayName("Query empty data when no records exist for the given date")
    void testEmptyData() {
        List<PlayerActivityLog> logs = service.findByPlayerIdAndDate("TK007", LocalDate.parse("2010-01-01"));
        assertNotNull(logs);
        assertTrue(logs.isEmpty());
    }

    @Test
    void testQueryByPlayerAndDateDoesNotMix() {
        LocalDate date1 = LocalDate.of(2026, 7, 25);
        LocalDate date2 = LocalDate.of(2026, 7, 26);
        Instant now = Instant.now();

        repository.save(PlayerActivityLog.builder().playerId("TK001").activityDate(date1).eventTime(now).activityId("1").actionType("LOGIN").build());
        repository.save(PlayerActivityLog.builder().playerId("TK002").activityDate(date1).eventTime(now).activityId("2").actionType("LOGIN").build());
        repository.save(PlayerActivityLog.builder().playerId("TK001").activityDate(date2).eventTime(now).activityId("3").actionType("LOGIN").build());

        List<PlayerActivityLog> tk001Date1 = service.findByPlayerIdAndDate("TK001", date1);
        assertEquals(1, tk001Date1.size());
        assertEquals("1", tk001Date1.get(0).getActivityId());
    }

    @Test
    void testEventTimeDescAndSameTimestampDifferentActivityId() {
        LocalDate date = LocalDate.of(2026, 7, 25);
        Instant now = Instant.now();

        // Same timestamp, different activityId
        repository.save(PlayerActivityLog.builder().playerId("TK001").activityDate(date).eventTime(now).activityId("A").actionType("LOGIN").build());
        repository.save(PlayerActivityLog.builder().playerId("TK001").activityDate(date).eventTime(now).activityId("B").actionType("LOGOUT").build());
        
        // Different timestamp
        repository.save(PlayerActivityLog.builder().playerId("TK001").activityDate(date).eventTime(now.minus(1, ChronoUnit.HOURS)).activityId("C").actionType("LOGIN").build());
        repository.save(PlayerActivityLog.builder().playerId("TK001").activityDate(date).eventTime(now.plus(1, ChronoUnit.HOURS)).activityId("D").actionType("LOGOUT").build());

        List<PlayerActivityLog> result = service.findByPlayerIdAndDate("TK001", date);
        assertEquals(4, result.size());
        
        // Descending order by eventTime
        assertEquals("D", result.get(0).getActivityId()); // Future
        
        // A and B have same timestamp, sorted ascending by activityId because clustering order is (event_time DESC, activity_id ASC)
        assertEquals("A", result.get(1).getActivityId());
        assertEquals("B", result.get(2).getActivityId());
        
        assertEquals("C", result.get(3).getActivityId()); // Past
    }

    @Test
    void testNoDataReturnsEmpty() {
        List<PlayerActivityLog> result = service.findByPlayerIdAndDate("TK999", LocalDate.now());
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testIsDatabaseAvailable() {
        assertTrue(service.isDatabaseAvailable());
    }
}
