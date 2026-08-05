package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.domain.redis.HotItemCache;

import java.util.List;

/**
 * Interface service cho cache vật phẩm hot trên Redis.
 */
public interface HotItemCacheService {

    List<HotItemCache> getHotItems();

    boolean clearCache();

    boolean rebuildCacheFromMongo();

    boolean isDatabaseAvailable();
}
