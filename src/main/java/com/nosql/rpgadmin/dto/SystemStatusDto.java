package com.nosql.rpgadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO cho trạng thái hệ thống.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemStatusDto {

    private String activeProfile;
    private String javaVersion;
    private String springBootVersion;
    private String appVersion;
    private long uptimeSeconds;

    // MongoDB
    private String mongoStatus;
    private String mongoHost;
    private String mongoPort;
    private String mongoDatabase;
    private Long mongoResponseMs;
    private String mongoError;

    // Redis
    private String redisStatus;
    private String redisHost;
    private String redisPort;
    private Long redisResponseMs;
    private String redisError;

    // Cassandra
    private String cassandraStatus;
    private String cassandraContactPoints;
    private String cassandraPort;
    private String cassandraKeyspace;
    private Long cassandraResponseMs;
    private String cassandraError;

    // Neo4j
    private String neo4jStatus;
    private String neo4jHost;
    private String neo4jPort;
    private Long neo4jResponseMs;
    private String neo4jError;
}
