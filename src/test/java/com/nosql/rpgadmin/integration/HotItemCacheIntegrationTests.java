package com.nosql.rpgadmin.integration;

import com.nosql.rpgadmin.domain.mongodb.GiaoDichVatPham;
import com.nosql.rpgadmin.domain.mongodb.VatPham;
import com.nosql.rpgadmin.domain.redis.HotItemCache;
import com.nosql.rpgadmin.service.database.HotItemCacheServiceDocker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
@ActiveProfiles("docker")
public class HotItemCacheIntegrationTests {

    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0");

    @Container
    static GenericContainer<?> redisContainer = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void setProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
        registry.add("spring.data.mongodb.database", () -> "rpg_nosql_test");
        registry.add("app.database.neo4j.enabled", () -> "false");
        registry.add("spring.neo4j.uri", () -> "bolt://localhost:7687");
        registry.add("spring.data.redis.host", redisContainer::getHost);
        registry.add("spring.data.redis.port", () -> redisContainer.getMappedPort(6379));
        registry.add("HOT_ITEMS_TTL_SECONDS", () -> "600");
        registry.add("HOT_ITEMS_LIMIT", () -> "3"); // Test top 3
    }

    @Autowired
    private HotItemCacheServiceDocker hotItemCacheService;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @BeforeEach
    void setUp() {
        mongoTemplate.dropCollection(GiaoDichVatPham.class);
        mongoTemplate.dropCollection(VatPham.class);
        redisTemplate.getConnectionFactory().getConnection().serverCommands().flushDb();
        
        // Insert VatPham
        mongoTemplate.save(VatPham.builder().maVatPham("VP1").tenVatPham("Kiem go").build());
        mongoTemplate.save(VatPham.builder().maVatPham("VP2").tenVatPham("Ao giap").build());
        mongoTemplate.save(VatPham.builder().maVatPham("VP3").tenVatPham("Binh mau").build());
        mongoTemplate.save(VatPham.builder().maVatPham("VP4").tenVatPham("Binh mana").build());

        // Insert GiaoDichVatPham (success)
        insertGiaoDich("VP1", "success", 5); // count = 5
        insertGiaoDich("VP2", "success", 3); // count = 3
        insertGiaoDich("VP3", "success", 8); // count = 8
        insertGiaoDich("VP4", "success", 1); // count = 1
        
        // Insert GiaoDichVatPham (pending/failed)
        insertGiaoDich("VP4", "pending", 10); // should be ignored
        insertGiaoDich("VP2", "failed", 5);   // should be ignored
    }

    private void insertGiaoDich(String maVatPham, String trangThai, int count) {
        for (int i = 0; i < count; i++) {
            mongoTemplate.save(GiaoDichVatPham.builder()
                    .maVatPham(maVatPham)
                    .trangThai(trangThai)
                    .build());
        }
    }

    @Test
    void shouldRebuildCacheAndReturnTopItems() {
        // Arrange & Act
        boolean rebuildResult = hotItemCacheService.rebuildCacheFromMongo();
        
        // Assert
        assertThat(rebuildResult).isTrue();
        
        List<HotItemCache> hotItems = hotItemCacheService.getHotItems();
        assertThat(hotItems).hasSize(3); // Limited to 3
        
        // Check order (descending by luotGiaoDich)
        assertThat(hotItems.get(0).getMaVatPham()).isEqualTo("VP3");
        assertThat(hotItems.get(0).getTenVatPham()).isEqualTo("Binh mau");
        assertThat(hotItems.get(0).getLuotGiaoDich()).isEqualTo(8);
        assertThat(hotItems.get(0).getDiemPhoiBien()).isEqualTo(8.0);
        assertThat(hotItems.get(0).getTtlSeconds()).isGreaterThan(0);
        assertThat(hotItems.get(0).getThoiDiemTao()).isNotNull();

        assertThat(hotItems.get(1).getMaVatPham()).isEqualTo("VP1");
        assertThat(hotItems.get(1).getLuotGiaoDich()).isEqualTo(5);

        assertThat(hotItems.get(2).getMaVatPham()).isEqualTo("VP2");
        assertThat(hotItems.get(2).getLuotGiaoDich()).isEqualTo(3);

        // Check if all 3 keys are present in Redis and have TTL > 0
        Long zsetTtl = redisTemplate.getExpire("cache:hot_items");
        Long hashTtl = redisTemplate.getExpire("cache:hot_items:names");
        Long metaTtl = redisTemplate.getExpire("cache:hot_items:meta");

        assertThat(zsetTtl).isGreaterThan(0);
        assertThat(hashTtl).isGreaterThan(0);
        assertThat(metaTtl).isGreaterThan(0);
        
        assertThat(redisTemplate.hasKey("cache:hot_items")).isTrue();
        assertThat(redisTemplate.hasKey("cache:hot_items:names")).isTrue();
        assertThat(redisTemplate.hasKey("cache:hot_items:meta")).isTrue();
    }
    
    @Test
    void shouldReturnEmptyListWhenCacheDoesNotExist() {
        // Clear cache first just in case
        hotItemCacheService.clearCache();
        
        List<HotItemCache> hotItems = hotItemCacheService.getHotItems();
        assertThat(hotItems).isEmpty();
    }
    
    @Test
    void shouldClearCacheSuccessfully() {
        hotItemCacheService.rebuildCacheFromMongo();
        assertThat(hotItemCacheService.getHotItems()).isNotEmpty();
        
        boolean clearResult = hotItemCacheService.clearCache();
        assertThat(clearResult).isTrue();
        
        assertThat(hotItemCacheService.getHotItems()).isEmpty();
    }
}
