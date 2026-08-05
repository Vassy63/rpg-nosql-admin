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
                // MongoDB - không hiển thị password hay connection string
                .mongoStatus(databaseHealthService.getMongoStatus())
                .mongoHost("Không cấu hình")
                .mongoPort("27017")
                .mongoDatabase("Không cấu hình")
                // Redis
                .redisStatus(databaseHealthService.getRedisStatus())
                .redisHost("Không cấu hình")
                .redisPort("6379")
                // Cassandra
                .cassandraStatus(databaseHealthService.getCassandraStatus())
                .cassandraContactPoints("Không cấu hình")
                .cassandraPort("9042")
                .cassandraKeyspace("Không cấu hình")
                // Neo4j
                .neo4jStatus(databaseHealthService.getNeo4jStatus())
                .neo4jHost("Không cấu hình")
                .neo4jPort("7687")
                .build();

        model.addAttribute("status", status);
        model.addAttribute("pageTitle", "Trạng thái Hệ thống");
        model.addAttribute("activePage", "system-status");
        return "system/status";
    }
}
