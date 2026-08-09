package com.nosql.rpgadmin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.cassandra.CassandraAutoConfiguration;
import org.springframework.boot.autoconfigure.data.cassandra.CassandraDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.cassandra.CassandraRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.data.neo4j.Neo4jDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.neo4j.Neo4jRepositoriesAutoConfiguration;
//import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.neo4j.Neo4jAutoConfiguration;

/**
 * Main application class.
 *
 * Profile "ui":
 * - Tất cả DB bị exclude qua application-ui.yml (Spring auto-configuration
 * exclusion)
 * - Sử dụng service implementation Unavailable
 *
 * Profile "docker":
 * - Chỉ MongoDB được kết nối (qua spring-boot-starter-data-mongodb)
 * - Redis, Cassandra, Neo4j vẫn bị exclude tại đây (không triển khai trong giai
 * đoạn này)
 * - Service MongoDB thật được load (@Profile("docker"))
 */
@SpringBootApplication(exclude = {
        // Redis - repositories exclude
        RedisRepositoriesAutoConfiguration.class,
        // Cassandra - chưa triển khai
        CassandraAutoConfiguration.class,
        CassandraDataAutoConfiguration.class,
        CassandraRepositoriesAutoConfiguration.class
})
public class RpgNoSqlAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(RpgNoSqlAdminApplication.class, args);
    }
}
