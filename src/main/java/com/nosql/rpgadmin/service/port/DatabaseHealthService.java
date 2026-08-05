package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.DashboardDto;

/**
 * Interface service cho sức khỏe database và dashboard tổng hợp.
 */
public interface DatabaseHealthService {

    String getMongoStatus();

    String getRedisStatus();

    String getCassandraStatus();

    String getNeo4jStatus();
}
