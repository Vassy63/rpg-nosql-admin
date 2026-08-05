package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.domain.redis.HotItemCache;
import com.nosql.rpgadmin.service.port.HotItemCacheService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * Implementation cho profile UI. Không kết nối Redis.
 */
@Service
@Profile("ui")
public class HotItemCacheServiceUnavailable implements HotItemCacheService {

    @Override
    public List<HotItemCache> getHotItems() {
        return Collections.emptyList();
    }

    @Override
    public boolean clearCache() {
        return false;
    }

    @Override
    public boolean rebuildCacheFromMongo() {
        return false;
    }

    @Override
    public boolean isDatabaseAvailable() {
        return false;
    }
}
