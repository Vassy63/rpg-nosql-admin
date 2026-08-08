package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.domain.redis.HotItemCache;
import com.nosql.rpgadmin.service.port.HotItemCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations.TypedTuple;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * MongoDB + Redis implementation của HotItemCacheService.
 * Kích hoạt ở profile "docker".
 */
@Slf4j
@Service
@Profile("docker")
public class HotItemCacheServiceDocker implements HotItemCacheService {

    private static final String KEY_HOT_ITEMS = "cache:hot_items";
    private static final String KEY_HOT_ITEMS_NAMES = "cache:hot_items:names";
    private static final String KEY_HOT_ITEMS_META = "cache:hot_items:meta";

    private final StringRedisTemplate redisTemplate;
    private final MongoTemplate mongoTemplate;

    @Value("${HOT_ITEMS_TTL_SECONDS:600}")
    private long ttlSeconds;

    @Value("${HOT_ITEMS_LIMIT:10}")
    private int limit;

    public HotItemCacheServiceDocker(StringRedisTemplate redisTemplate, MongoTemplate mongoTemplate) {
        this.redisTemplate = redisTemplate;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<HotItemCache> getHotItems() {
        if (!isDatabaseAvailable()) {
            return Collections.emptyList();
        }

        try {
            if (Boolean.FALSE.equals(redisTemplate.hasKey(KEY_HOT_ITEMS))) {
                return Collections.emptyList();
            }

            Set<TypedTuple<String>> topItems = redisTemplate.opsForZSet().reverseRangeWithScores(KEY_HOT_ITEMS, 0, -1);
            if (topItems == null || topItems.isEmpty()) {
                return Collections.emptyList();
            }

            List<String> itemIds = topItems.stream()
                    .map(TypedTuple::getValue)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            List<Object> namesObj = redisTemplate.opsForHash().multiGet(KEY_HOT_ITEMS_NAMES, Collections.unmodifiableList(itemIds));
            Long expire = redisTemplate.getExpire(KEY_HOT_ITEMS);
            String metaStr = redisTemplate.opsForValue().get(KEY_HOT_ITEMS_META);
            
            LocalDateTime thoiDiemTao = null;
            if (metaStr != null) {
                try {
                    thoiDiemTao = LocalDateTime.ofInstant(Instant.ofEpochMilli(Long.parseLong(metaStr)), ZoneId.systemDefault());
                } catch (Exception ignored) {
                }
            }

            List<HotItemCache> result = new ArrayList<>();
            int idx = 0;
            for (TypedTuple<String> tuple : topItems) {
                String maVatPham = tuple.getValue();
                Double score = tuple.getScore();
                String tenVatPham = namesObj != null && namesObj.size() > idx && namesObj.get(idx) != null 
                        ? namesObj.get(idx).toString() : "Không xác định";

                HotItemCache cache = HotItemCache.builder()
                        .maVatPham(maVatPham)
                        .tenVatPham(tenVatPham)
                        .luotGiaoDich(score != null ? score.longValue() : 0L)
                        .diemPhoiBien(score)
                        .ttlSeconds(expire != null && expire > 0 ? expire : 0L)
                        .thoiDiemTao(thoiDiemTao)
                        .build();
                result.add(cache);
                idx++;
            }
            return result;
        } catch (Exception e) {
            log.error("Lỗi lấy dữ liệu từ Redis", e);
            return Collections.emptyList();
        }
    }

    @Override
    public boolean clearCache() {
        if (!isDatabaseAvailable()) {
            return false;
        }
        try {
            redisTemplate.delete(Arrays.asList(KEY_HOT_ITEMS, KEY_HOT_ITEMS_NAMES, KEY_HOT_ITEMS_META));
            return true;
        } catch (Exception e) {
            log.error("Lỗi xóa cache Redis", e);
            return false;
        }
    }

    @Override
    public boolean rebuildCacheFromMongo() {
        if (!isDatabaseAvailable()) {
            return false;
        }
        
        try {
            // Aggregation from MongoDB
            Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("trangThai").is("success")
                                    .and("maVatPham").ne(null).ne("")),
                Aggregation.group("maVatPham").count().as("luotGiaoDich"),
                Aggregation.sort(Sort.Direction.DESC, "luotGiaoDich")
                           .and(Sort.Direction.ASC, "_id"),
                Aggregation.limit(limit)
            );

            AggregationResults<org.bson.Document> results = mongoTemplate.aggregate(aggregation, "giaodichvatpham", org.bson.Document.class);
            List<org.bson.Document> mappedResults = results.getMappedResults();
            
            if (mappedResults.isEmpty()) {
                // Clear existing if MongoDB returns empty
                clearCache();
                return true;
            }

            List<String> maVatPhamList = mappedResults.stream()
                .map(doc -> doc.getString("_id"))
                .collect(Collectors.toList());

            Query vatPhamQuery = new Query(Criteria.where("maVatPham").in(maVatPhamList));
            vatPhamQuery.fields().include("maVatPham", "tenVatPham");
            List<org.bson.Document> vatPhams = mongoTemplate.find(vatPhamQuery, org.bson.Document.class, "vatpham");
            Map<String, String> tenVatPhamMap = vatPhams.stream()
                .collect(Collectors.toMap(
                    doc -> doc.getString("maVatPham"),
                    doc -> doc.getString("tenVatPham"),
                    (a, b) -> a
                ));

            long currentTime = System.currentTimeMillis();

            // Redis transaction using MULTI/EXEC for atomic cache replacement
            redisTemplate.execute(new org.springframework.data.redis.core.SessionCallback<List<Object>>() {
                @Override
                public <K, V> List<Object> execute(org.springframework.data.redis.core.RedisOperations<K, V> operations) throws org.springframework.dao.DataAccessException {
                    @SuppressWarnings("unchecked")
                    org.springframework.data.redis.core.RedisOperations<String, String> ops = (org.springframework.data.redis.core.RedisOperations<String, String>) operations;
                    ops.multi();
                    
                    ops.delete(Arrays.asList(KEY_HOT_ITEMS, KEY_HOT_ITEMS_NAMES, KEY_HOT_ITEMS_META));
                    
                    for (org.bson.Document doc : mappedResults) {
                        String maVatPham = doc.getString("_id");
                        Double score = (double) doc.getInteger("luotGiaoDich", 0);
                        String tenVatPham = tenVatPhamMap.getOrDefault(maVatPham, "Không xác định");
                        
                        ops.opsForZSet().add(KEY_HOT_ITEMS, maVatPham, score);
                        ops.opsForHash().put(KEY_HOT_ITEMS_NAMES, maVatPham, tenVatPham);
                    }
                    
                    ops.opsForValue().set(KEY_HOT_ITEMS_META, String.valueOf(currentTime));
                    
                    ops.expire(KEY_HOT_ITEMS, java.time.Duration.ofSeconds(ttlSeconds));
                    ops.expire(KEY_HOT_ITEMS_NAMES, java.time.Duration.ofSeconds(ttlSeconds));
                    ops.expire(KEY_HOT_ITEMS_META, java.time.Duration.ofSeconds(ttlSeconds));
                    
                    return ops.exec();
                }
            });
            
            return true;
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi MongoDB khi tạo lại cache", e);
            // Rebuild failure keeps old cache
            return false;
        } catch (Exception e) {
            log.error("Lỗi tạo lại cache Redis", e);
            return false;
        }
    }

    @Override
    public boolean isDatabaseAvailable() {
        try {
            String ping = redisTemplate.getConnectionFactory().getConnection().ping();
            return ping != null;
        } catch (Exception e) {
            return false;
        }
    }
}
