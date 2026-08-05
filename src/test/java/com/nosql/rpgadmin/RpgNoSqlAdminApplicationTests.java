package com.nosql.rpgadmin;

import com.nosql.rpgadmin.service.port.VatPhamService;
import com.nosql.rpgadmin.service.port.GiaoDichService;
import com.nosql.rpgadmin.service.port.DatabaseHealthService;
import com.nosql.rpgadmin.service.port.DashboardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test cho profile "ui".
 * Kiểm tra:
 *   1. Application context load thành công (không kết nối DB).
 *   2. Service implementations đúng (Unavailable impls).
 *   3. Không có dữ liệu giả được trả về.
 */
@SpringBootTest
@ActiveProfiles("ui")
@DisplayName("Application Context - Profile UI")
class RpgNoSqlAdminApplicationTests {

    @Autowired
    private VatPhamService vatPhamService;

    @Autowired
    private GiaoDichService giaoDichService;

    @Autowired
    private DatabaseHealthService databaseHealthService;

    @Autowired
    private DashboardService dashboardService;

    @Test
    @DisplayName("Context load thành công với profile ui")
    void contextLoads() {
        // Chỉ cần không throw exception là PASS
        assertThat(vatPhamService).isNotNull();
        assertThat(giaoDichService).isNotNull();
        assertThat(databaseHealthService).isNotNull();
    }

    @Test
    @DisplayName("Profile ui: Database not available")
    void profileUi_DatabaseNotAvailable() {
        assertThat(vatPhamService.isDatabaseAvailable()).isFalse();
        assertThat(giaoDichService.isDatabaseAvailable()).isFalse();
    }

    @Test
    @DisplayName("Profile ui: VatPhamService trả danh sách rỗng, không mock data")
    void profileUi_VatPhamService_ReturnsEmpty() {
        var items = vatPhamService.findAll();
        assertThat(items).isNotNull().isEmpty();

        var paged = vatPhamService.findAll(0, 20, null, null, null, null, null);
        assertThat(paged).isNotNull().isEmpty();

        var found = vatPhamService.findByMaVatPham("VP001");
        assertThat(found).isEmpty();

        assertThat(vatPhamService.count()).isZero();
        assertThat(vatPhamService.existsByMaVatPham("VP001")).isFalse();
    }

    @Test
    @DisplayName("Profile ui: GiaoDichService trả danh sách rỗng, không mock data")
    void profileUi_GiaoDichService_ReturnsEmpty() {
        var items = giaoDichService.findAll(0, 20, null, null, null, null, null, null, null);
        assertThat(items).isNotNull().isEmpty();

        var found = giaoDichService.findByMaGiaoDich("GD001");
        assertThat(found).isEmpty();

        assertThat(giaoDichService.count()).isZero();
    }

    @Test
    @DisplayName("Profile ui: DatabaseHealthService trả Not configured cho tất cả DB")
    void profileUi_DatabaseHealth_NotConfigured() {
        assertThat(databaseHealthService.getMongoStatus()).isEqualTo("Not configured");
        assertThat(databaseHealthService.getRedisStatus()).isEqualTo("Not configured");
        assertThat(databaseHealthService.getCassandraStatus()).isEqualTo("Not configured");
        assertThat(databaseHealthService.getNeo4jStatus()).isEqualTo("Not configured");
    }

    @Test
    @DisplayName("Profile ui: Dashboard stats hiển thị 0 cho tất cả số liệu")
    void profileUi_DashboardStats_AllZero() {
        var viewDto = dashboardService.getDashboardData();
        assertThat(viewDto).isNotNull();
        assertThat(viewDto.getStats().getTongSoVatPham()).isZero();
        assertThat(viewDto.getStats().getTongSoGiaoDich()).isZero();
        assertThat(viewDto.getStats().getTongSoTaiKhoan()).isZero();
        assertThat(viewDto.getMongoStatus()).isEqualTo("Not configured");
        assertThat(viewDto.getActiveProfile()).isEqualTo("ui");
    }
}
