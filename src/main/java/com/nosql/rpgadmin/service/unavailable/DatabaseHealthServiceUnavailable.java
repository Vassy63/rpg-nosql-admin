package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.dto.DashboardDto;
import com.nosql.rpgadmin.service.port.DatabaseHealthService;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

/**
 * Implementation cho profile UI.
 * Trả trạng thái "Not configured" cho tất cả database.
 * Dashboard hiển thị số 0.
 */
@Service
@Profile("ui")
public class DatabaseHealthServiceUnavailable implements DatabaseHealthService {

    private final Environment environment;

    public DatabaseHealthServiceUnavailable(Environment environment) {
        this.environment = environment;
    }

    @Override
    public String getMongoStatus() {
        return "Not configured";
    }

    @Override
    public String getRedisStatus() {
        return "Not configured";
    }

    @Override
    public String getCassandraStatus() {
        return "Not configured";
    }

    @Override
    public String getNeo4jStatus() {
        return "Not configured";
    }
}
