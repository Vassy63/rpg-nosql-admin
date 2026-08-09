package com.nosql.rpgadmin.service.database;

import com.datastax.oss.driver.api.core.CqlSession;
import com.nosql.rpgadmin.repository.mongodb.GiaoDichVatPhamRepository;
import com.nosql.rpgadmin.repository.mongodb.VatPhamRepository;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.neo4j.driver.Driver;
import org.springframework.core.env.Environment;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DatabaseHealthServiceDockerTest {

    @Mock
    private MongoTemplate mongoTemplate;
    @Mock
    private VatPhamRepository vatPhamRepository;
    @Mock
    private GiaoDichVatPhamRepository giaoDichVatPhamRepository;
    @Mock
    private Environment environment;
    @Mock
    private RedisConnectionFactory redisConnectionFactory;
    @Mock
    private CqlSession cqlSession;
    @Mock
    private Driver neo4jDriver;

    private DatabaseHealthServiceDocker databaseHealthService;

    @BeforeEach
    void setUp() {
        databaseHealthService = new DatabaseHealthServiceDocker(
                mongoTemplate, vatPhamRepository, giaoDichVatPhamRepository, environment,
                redisConnectionFactory, cqlSession, neo4jDriver
        );
    }

    @Test
    @DisplayName("MongoDB: Configured and connection OK -> Connected")
    void testMongoConnected() {
        when(environment.getProperty("app.database.mongodb.enabled", "false")).thenReturn("true");
        com.mongodb.client.MongoDatabase db = mock(com.mongodb.client.MongoDatabase.class);
        when(mongoTemplate.getDb()).thenReturn(db);
        Document mockResult = new Document("ok", 1.0);
        when(db.runCommand(any(Document.class))).thenReturn(mockResult);

        String status = databaseHealthService.getMongoStatus();
        assertThat(status).isEqualTo("Connected");
    }

    @Test
    @DisplayName("Redis: Configured and PONG -> Connected")
    void testRedisConnected() {
        when(environment.getProperty("app.database.redis.enabled", "false")).thenReturn("true");
        RedisConnection connection = mock(RedisConnection.class);
        when(redisConnectionFactory.getConnection()).thenReturn(connection);
        when(connection.ping()).thenReturn("PONG");

        String status = databaseHealthService.getRedisStatus();
        assertThat(status).isEqualTo("Connected");
    }

    @Test
    @DisplayName("Cassandra: Configured and session OK -> Connected")
    void testCassandraConnected() {
        when(environment.getProperty("app.database.cassandra.enabled", "false")).thenReturn("true");
        when(cqlSession.execute("SELECT release_version FROM system.local")).thenReturn(null); // Return doesn't matter for the test, just no exception

        String status = databaseHealthService.getCassandraStatus();
        assertThat(status).isEqualTo("Connected");
    }

    @Test
    @DisplayName("Neo4j: Configured and connectivity OK -> Connected")
    void testNeo4jConnected() {
        when(environment.getProperty("app.database.neo4j.enabled", "false")).thenReturn("true");
        doNothing().when(neo4jDriver).verifyConnectivity();

        String status = databaseHealthService.getNeo4jStatus();
        assertThat(status).isEqualTo("Connected");
    }

    @Test
    @DisplayName("Configured but connection exception -> Disconnected")
    void testConnectionException() {
        // Mongo
        when(environment.getProperty("app.database.mongodb.enabled", "false")).thenReturn("true");
        when(mongoTemplate.getDb()).thenThrow(new RuntimeException("Mongo Error"));
        assertThat(databaseHealthService.getMongoStatus()).isEqualTo("Disconnected");

        // Redis
        when(environment.getProperty("app.database.redis.enabled", "false")).thenReturn("true");
        when(redisConnectionFactory.getConnection()).thenThrow(new RuntimeException("Redis Error"));
        assertThat(databaseHealthService.getRedisStatus()).isEqualTo("Disconnected");

        // Cassandra
        when(environment.getProperty("app.database.cassandra.enabled", "false")).thenReturn("true");
        when(cqlSession.execute("SELECT release_version FROM system.local")).thenThrow(new RuntimeException("Cassandra Error"));
        assertThat(databaseHealthService.getCassandraStatus()).isEqualTo("Disconnected");

        // Neo4j
        when(environment.getProperty("app.database.neo4j.enabled", "false")).thenReturn("true");
        doThrow(new RuntimeException("Neo4j Error")).when(neo4jDriver).verifyConnectivity();
        assertThat(databaseHealthService.getNeo4jStatus()).isEqualTo("Disconnected");
    }

    @Test
    @DisplayName("Disabled -> Not configured")
    void testDisabled() {
        when(environment.getProperty("app.database.mongodb.enabled", "false")).thenReturn("false");
        when(environment.getProperty("app.database.redis.enabled", "false")).thenReturn("false");
        when(environment.getProperty("app.database.cassandra.enabled", "false")).thenReturn("false");
        when(environment.getProperty("app.database.neo4j.enabled", "false")).thenReturn("false");

        assertThat(databaseHealthService.getMongoStatus()).isEqualTo("Not configured");
        assertThat(databaseHealthService.getRedisStatus()).isEqualTo("Not configured");
        assertThat(databaseHealthService.getCassandraStatus()).isEqualTo("Not configured");
        assertThat(databaseHealthService.getNeo4jStatus()).isEqualTo("Not configured");
    }
}
