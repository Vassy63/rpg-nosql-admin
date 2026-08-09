package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.dto.DashboardViewDto;
import com.nosql.rpgadmin.service.port.ClassNhanVatService;
import com.nosql.rpgadmin.service.port.DashboardProvider;
import com.nosql.rpgadmin.service.port.DatabaseHealthService;
import com.nosql.rpgadmin.service.port.GiaoDichService;
import com.nosql.rpgadmin.service.port.NhanVatService;
import com.nosql.rpgadmin.service.port.TaiKhoanService;
import com.nosql.rpgadmin.service.port.VatPhamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;

import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class DashboardServiceDockerTest {

    @Mock private VatPhamService vatPhamService;
    @Mock private GiaoDichService giaoDichService;
    @Mock private DatabaseHealthService databaseHealthService;
    @Mock private Environment environment;
    @Mock private ObjectProvider<DashboardProvider> dashboardProviders;
    @Mock private TaiKhoanService taiKhoanService;
    @Mock private NhanVatService nhanVatService;
    @Mock private ClassNhanVatService classNhanVatService;

    private DashboardServiceDocker dashboardService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(environment.getActiveProfiles()).thenReturn(new String[]{"docker"});
        when(databaseHealthService.getMongoStatus()).thenReturn("Connected");
        dashboardService = new DashboardServiceDocker(
                vatPhamService, giaoDichService, databaseHealthService, environment,
                dashboardProviders, taiKhoanService, nhanVatService, classNhanVatService
        );
    }

    @Test
    @DisplayName("Dashboard should aggregate data from services")
    void testDashboardData() {
        // A. Total account
        when(taiKhoanService.count()).thenReturn(7L);
        // C. Account status
        when(taiKhoanService.countByTrangThai("active")).thenReturn(5L);
        when(taiKhoanService.countByTrangThai("inactive")).thenReturn(1L);
        when(taiKhoanService.countByTrangThai("banned")).thenReturn(1L);
        // D. Character
        when(nhanVatService.count()).thenReturn(10L);
        // E. Class
        when(classNhanVatService.count()).thenReturn(5L);
        // F. Item
        when(vatPhamService.count()).thenReturn(15L);
        // G. Transaction
        when(giaoDichService.count()).thenReturn(17L);
        // H. Item rarity
        when(vatPhamService.countByDoHiem()).thenReturn(Map.of("Common", 3L, "Epic", 5L));

        DashboardViewDto view = dashboardService.getDashboardData();

        assertThat(view.getStats().getTongSoTaiKhoan()).isEqualTo(7);
        assertThat(view.getStats().getTaiKhoanActive()).isEqualTo(5);
        assertThat(view.getStats().getTaiKhoanInactive()).isEqualTo(1);
        assertThat(view.getStats().getTaiKhoanBanned()).isEqualTo(1);
        assertThat(view.getStats().getTongSoNhanVat()).isEqualTo(10);
        assertThat(view.getStats().getTongSoClass()).isEqualTo(5);
        assertThat(view.getStats().getTongSoVatPham()).isEqualTo(15);
        assertThat(view.getStats().getTongSoGiaoDich()).isEqualTo(17);
        assertThat(view.isAccountsImplemented()).isTrue();

        assertThat(view.getAccountStatusChart().getLabels()).containsExactly("Đang hoạt động", "Không hoạt động", "Bị cấm");
        assertThat(view.getAccountStatusChart().getData()).containsExactly(5L, 1L, 1L);

        assertThat(view.getItemRarityChart().getLabels()).contains("Common", "Epic");
    }
}
