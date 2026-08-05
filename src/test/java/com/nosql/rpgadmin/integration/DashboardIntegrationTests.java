package com.nosql.rpgadmin.integration;

import com.nosql.rpgadmin.dto.DashboardViewDto;
import com.nosql.rpgadmin.dto.PopularItemDto;
import com.nosql.rpgadmin.service.port.DashboardService;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("docker")
@TestPropertySource(properties = {
    "spring.data.mongodb.uri=mongodb://root:rootpassword@localhost:27018/rpg_nosql_test?authSource=admin"
})
public class DashboardIntegrationTests {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    public void setup() {
        // Xóa data cũ
        mongoTemplate.dropCollection("vatpham");
        mongoTemplate.dropCollection("giaodichvatpham");

        // Insert test data vatpham
        mongoTemplate.insert(new Document("_id", "VP001").append("maVatPham", "VP001").append("tenVatPham", "Kiếm Sắt").append("doHiem", "Common"), "vatpham");
        mongoTemplate.insert(new Document("_id", "VP002").append("maVatPham", "VP002").append("tenVatPham", "Khiên Vàng").append("doHiem", "Rare"), "vatpham");
        mongoTemplate.insert(new Document("_id", "VP003").append("maVatPham", "VP003").append("tenVatPham", "Bình Máu").append("doHiem", "Common"), "vatpham");

        // Insert test data giaodichvatpham
        // VP001 xuất hiện 2 lần, tổng số lượng = 5
        mongoTemplate.insert(new Document("maGiaoDich", "GD01").append("maVatPham", "VP001").append("soLuong", 2).append("loaiGiaoDich", "Mua"), "giaodichvatpham");
        mongoTemplate.insert(new Document("maGiaoDich", "GD02").append("maVatPham", "VP001").append("soLuong", 3).append("loaiGiaoDich", "Bán"), "giaodichvatpham");
        
        // VP002 xuất hiện 1 lần, tổng số lượng = 1
        mongoTemplate.insert(new Document("maGiaoDich", "GD03").append("maVatPham", "VP002").append("soLuong", 1).append("loaiGiaoDich", "Mua"), "giaodichvatpham");
    }

    @Test
    public void testGetDashboardData_WithDockerProfile_ReturnsRealStats() {
        DashboardViewDto result = dashboardService.getDashboardData();

        assertNotNull(result);
        assertEquals("Connected", result.getMongoStatus());
        
        // Tổng số
        assertEquals(3, result.getStats().getTongSoVatPham());
        assertEquals(3, result.getStats().getTongSoGiaoDich());

        // Phân bố độ hiếm: Common (2), Rare (1)
        assertNotNull(result.getItemRarityChart());
        assertTrue(result.getItemRarityChart().getLabels().contains("Common"));
        
        // Top Items (VP001 > VP002)
        List<PopularItemDto> topItems = result.getTopItems();
        assertFalse(topItems.isEmpty());
        
        PopularItemDto top1 = topItems.get(0);
        assertEquals("VP001", top1.getMaVatPham());
        assertEquals("Kiếm Sắt", top1.getTenVatPham());
        assertEquals(2, top1.getSoLanXuatHien());
        assertEquals(5, top1.getTongSoLuong());
    }
}
