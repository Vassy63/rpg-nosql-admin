package com.nosql.rpgadmin.service.database;

//import com.nosql.rpgadmin.dto.DashboardDto;
import com.nosql.rpgadmin.repository.mongodb.GiaoDichVatPhamRepository;
import com.nosql.rpgadmin.repository.mongodb.VatPhamRepository;
import com.nosql.rpgadmin.service.port.DatabaseHealthService;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

/**
 * Implementation cho profile Docker.
 * MongoDB: kết nối thật và ping để kiểm tra.
 * Redis, Cassandra, Neo4j: Not configured trong giai đoạn này.
 * Không hiển thị password hay URI có credential.
 */
@Slf4j
@Service
@Profile("docker")
public class DatabaseHealthServiceDocker implements DatabaseHealthService {

    private final MongoTemplate mongoTemplate;
    private final VatPhamRepository vatPhamRepository;
    private final GiaoDichVatPhamRepository giaoDichVatPhamRepository;
    private final Environment environment;
    private final org.springframework.data.redis.connection.RedisConnectionFactory redisConnectionFactory;
    private final com.datastax.oss.driver.api.core.CqlSession cqlSession;
    private final org.neo4j.driver.Driver neo4jDriver;

    public DatabaseHealthServiceDocker(MongoTemplate mongoTemplate,
                                       VatPhamRepository vatPhamRepository,
                                       GiaoDichVatPhamRepository giaoDichVatPhamRepository,
                                       Environment environment,
                                       org.springframework.data.redis.connection.RedisConnectionFactory redisConnectionFactory,
                                       com.datastax.oss.driver.api.core.CqlSession cqlSession,
                                       org.neo4j.driver.Driver neo4jDriver) {
        this.mongoTemplate = mongoTemplate;
        this.vatPhamRepository = vatPhamRepository;
        this.giaoDichVatPhamRepository = giaoDichVatPhamRepository;
        this.environment = environment;
        this.redisConnectionFactory = redisConnectionFactory;
        this.cqlSession = cqlSession;
        this.neo4jDriver = neo4jDriver;
    }

    @Override
    public String getMongoStatus() {
        if (!"true".equals(environment.getProperty("app.database.mongodb.enabled", "false"))) {
            return "Not configured";
        }
        try {
            Document result = mongoTemplate.getDb().runCommand(new Document("ping", 1));
            if (result.getDouble("ok") == 1.0) {
                return "Connected";
            }
            return "Disconnected";
        } catch (Exception e) {
            log.warn("MongoDB ping failed: {}", e.getMessage());
            return "Disconnected";
        }
    }

    @Override
    public String getRedisStatus() {
        if (!"true".equals(environment.getProperty("app.database.redis.enabled", "false"))) {
            return "Not configured";
        }
        try {
            String pong = redisConnectionFactory.getConnection().ping();
            if ("PONG".equalsIgnoreCase(pong)) {
                return "Connected";
            }
            return "Disconnected";
        } catch (Exception e) {
            log.warn("Redis ping failed: {}", e.getMessage());
            return "Disconnected";
        }
    }

    @Override
    public String getCassandraStatus() {
        if (!"true".equals(environment.getProperty("app.database.cassandra.enabled", "false"))) {
            return "Not configured";
        }
        try {
            cqlSession.execute("SELECT release_version FROM system.local");
            return "Connected";
        } catch (Exception e) {
            log.warn("Cassandra status check failed: {}", e.getMessage());
            return "Disconnected";
        }
    }

    @Override
    public String getNeo4jStatus() {
        if (!"true".equals(environment.getProperty("app.database.neo4j.enabled", "false"))) {
            return "Not configured";
        }
        try {
            neo4jDriver.verifyConnectivity();
            return "Connected";
        } catch (Exception e) {
            log.warn("Neo4j connectivity check failed: {}", e.getMessage());
            return "Disconnected";
        }
    }
}
