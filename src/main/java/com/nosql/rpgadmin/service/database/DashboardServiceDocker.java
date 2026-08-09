package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.dto.*;
import com.nosql.rpgadmin.service.port.DashboardProvider;
import com.nosql.rpgadmin.service.port.DashboardService;
import com.nosql.rpgadmin.service.port.DatabaseHealthService;
import com.nosql.rpgadmin.service.port.GiaoDichService;
import com.nosql.rpgadmin.service.port.VatPhamService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Implementation cho profile "docker".
 * Truy cập MongoDB thông qua các service interface để tạo dữ liệu tổng hợp.
 * Xử lý lỗi an toàn khi MongoDB mất kết nối.
 */
@Slf4j
@Service
@Profile("docker")
public class DashboardServiceDocker implements DashboardService {

    private final VatPhamService vatPhamService;
    private final GiaoDichService giaoDichService;
    private final DatabaseHealthService databaseHealthService;
    private final Environment environment;
    private final ObjectProvider<DashboardProvider> dashboardProviders;
    private final com.nosql.rpgadmin.service.port.TaiKhoanService taiKhoanService;
    private final com.nosql.rpgadmin.service.port.NhanVatService nhanVatService;
    private final com.nosql.rpgadmin.service.port.ClassNhanVatService classNhanVatService;

    public DashboardServiceDocker(VatPhamService vatPhamService,
                                  GiaoDichService giaoDichService,
                                  DatabaseHealthService databaseHealthService,
                                  Environment environment,
                                  ObjectProvider<DashboardProvider> dashboardProviders,
                                  com.nosql.rpgadmin.service.port.TaiKhoanService taiKhoanService,
                                  com.nosql.rpgadmin.service.port.NhanVatService nhanVatService,
                                  com.nosql.rpgadmin.service.port.ClassNhanVatService classNhanVatService) {
        this.vatPhamService = vatPhamService;
        this.giaoDichService = giaoDichService;
        this.databaseHealthService = databaseHealthService;
        this.environment = environment;
        this.dashboardProviders = dashboardProviders;
        this.taiKhoanService = taiKhoanService;
        this.nhanVatService = nhanVatService;
        this.classNhanVatService = classNhanVatService;
    }

    @Override
    public DashboardViewDto getDashboardData() {
        String[] profiles = environment.getActiveProfiles();
        String activeProfile = profiles.length > 0 ? profiles[0] : "docker";

        String mongoStatus = databaseHealthService.getMongoStatus();
        boolean isMongoConnected = "Connected".equals(mongoStatus);

        DashboardStatsDto stats = DashboardStatsDto.builder()
                .tongSoTaiKhoan(0)
                .taiKhoanActive(0)
                .taiKhoanInactive(0)
                .taiKhoanBanned(0)
                .tongSoNhanVat(0)
                .tongSoClass(0)
                .tongSoVatPham(0)
                .tongSoGiaoDich(0)
                .build();

        DashboardChartDto rarityChart = new DashboardChartDto(Collections.emptyList(), Collections.emptyList());
        DashboardChartDto typeChart = new DashboardChartDto(Collections.emptyList(), Collections.emptyList());
        List<PopularItemDto> topItems = Collections.emptyList();

        DashboardChartDto accountStatusChart = new DashboardChartDto(Collections.emptyList(), Collections.emptyList());

        if (isMongoConnected) {
            try {
                // Thống kê tổng số tài khoản, nhân vật, class
                long totalAccounts = taiKhoanService.count();
                long activeAccounts = taiKhoanService.countByTrangThai("active");
                long inactiveAccounts = taiKhoanService.countByTrangThai("inactive");
                long bannedAccounts = taiKhoanService.countByTrangThai("banned");
                
                stats.setTongSoTaiKhoan((int) totalAccounts);
                stats.setTaiKhoanActive((int) activeAccounts);
                stats.setTaiKhoanInactive((int) inactiveAccounts);
                stats.setTaiKhoanBanned((int) bannedAccounts);
                stats.setTongSoNhanVat((int) nhanVatService.count());
                stats.setTongSoClass((int) classNhanVatService.count());
                
                accountStatusChart = new DashboardChartDto(
                        List.of("Đang hoạt động", "Không hoạt động", "Bị cấm"),
                        List.of(activeAccounts, inactiveAccounts, bannedAccounts)
                );

                // Thống kê tổng số vật phẩm, giao dịch
                stats.setTongSoVatPham(vatPhamService.count());
                stats.setTongSoGiaoDich(giaoDichService.count());

                // Biểu đồ độ hiếm
                Map<String, Long> rarityData = vatPhamService.countByDoHiem();
                rarityChart = createChartDto(rarityData);

                // Biểu đồ giao dịch theo loại
                Map<String, Long> typeData = giaoDichService.countByLoaiGiaoDich();
                typeChart = createChartDto(typeData);

                // Top vật phẩm trong giao dịch
                topItems = giaoDichService.getTopItemsInGiaoDich(5);

            } catch (Exception e) {
                log.error("Lỗi khi lấy dữ liệu dashboard từ MongoDB", e);
                // Fallback nhẹ nhàng
            }
        }

        DashboardViewDto viewDto = DashboardViewDto.builder()
                .stats(stats)
                .accountsImplemented(true)
                .mongoStatus(mongoStatus)
                .redisStatus(databaseHealthService.getRedisStatus())
                .cassandraStatus(databaseHealthService.getCassandraStatus())
                .neo4jStatus(databaseHealthService.getNeo4jStatus())
                .activeProfile(activeProfile)
                .accountStatusChart(accountStatusChart)
                .itemRarityChart(rarityChart)
                .transactionTypeChart(typeChart)
                .topItems(topItems)
                .build();

        // Cho phép các provider khác (nếu có sau này) chèn thêm số liệu vào viewDto
        dashboardProviders.forEach(provider -> {
            try {
                provider.populateDashboard(viewDto);
            } catch (Exception e) {
                log.error("Lỗi từ DashboardProvider: " + provider.getClass().getName(), e);
            }
        });

        return viewDto;
    }

    private DashboardChartDto createChartDto(Map<String, Long> dataMap) {
        if (dataMap == null || dataMap.isEmpty()) {
            return new DashboardChartDto(Collections.emptyList(), Collections.emptyList());
        }
        List<String> labels = new ArrayList<>(dataMap.keySet());
        List<Long> data = new ArrayList<>(dataMap.values());
        return new DashboardChartDto(labels, data);
    }
}
