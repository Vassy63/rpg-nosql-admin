package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.dto.SystemStatusDto;
import com.nosql.rpgadmin.service.port.DatabaseHealthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.management.ManagementFactory;
import java.util.Optional;

/**
 * Controller cho trang trạng thái hệ thống.
 */
@Controller
@RequestMapping("/admin/system-status")
public class SystemStatusController {

    private final DatabaseHealthService databaseHealthService;
    private final Environment environment;
    private final Optional<BuildProperties> buildProperties;

    public SystemStatusController(DatabaseHealthService databaseHealthService,
                                   Environment environment,
                                   Optional<BuildProperties> buildProperties) {
        this.databaseHealthService = databaseHealthService;
        this.environment = environment;
        this.buildProperties = buildProperties;
    }

    @GetMapping
    public String systemStatus(Model model) {
        String[] profiles = environment.getActiveProfiles();
        String activeProfile = profiles.length > 0 ? profiles[0] : "ui";

        long uptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();
        long uptimeSec = uptimeMs / 1000;

        SystemStatusDto status = SystemStatusDto.builder()
                .activeProfile(activeProfile)
                .javaVersion(System.getProperty("java.version"))
                .springBootVersion(buildProperties.map(BuildProperties::getVersion).orElse("3.3.5"))
                .appVersion("1.0.0")
                .uptimeSeconds(uptimeSec)
                // MongoDB
                .mongoStatus(databaseHealthService.getMongoStatus())
                .mongoHost("localhost")
                .mongoPort("27018")
                .mongoDatabase(environment.getProperty("spring.data.mongodb.database", "Không cấu hình"))
                // Redis
                .redisStatus(databaseHealthService.getRedisStatus())
                .redisHost(environment.getProperty("spring.data.redis.host", "localhost"))
                .redisPort(environment.getProperty("spring.data.redis.port", "6380"))
                // Cassandra
                .cassandraStatus(databaseHealthService.getCassandraStatus())
                .cassandraContactPoints(environment.getProperty("spring.cassandra.contact-points", "localhost"))
                .cassandraPort(environment.getProperty("spring.cassandra.port", "9043"))
                .cassandraKeyspace(environment.getProperty("spring.cassandra.keyspace-name", "Không cấu hình"))
                // Neo4j
                .neo4jStatus(databaseHealthService.getNeo4jStatus())
                .neo4jHost("localhost")
                .neo4jPort("7688")
                .build();

        model.addAttribute("status", status);
        model.addAttribute("pageTitle", "Trạng thái Hệ thống");
        model.addAttribute("activePage", "system-status");
        return "system/status";
    }
}
