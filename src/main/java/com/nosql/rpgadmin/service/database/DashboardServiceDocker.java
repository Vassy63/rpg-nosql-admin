package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.dto.*;
import com.nosql.rpgadmin.service.port.*;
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

    private final TaiKhoanService taiKhoanService;
    private final NhanVatService nhanVatService;
    private final ClassNhanVatService classNhanVatService;
    private final VatPhamService vatPhamService;
    private final GiaoDichService giaoDichService;
    private final DatabaseHealthService databaseHealthService;
    private final Environment environment;
    private final ObjectProvider<DashboardProvider> dashboardProviders;

    public DashboardServiceDocker(TaiKhoanService taiKhoanService,
                                  NhanVatService nhanVatService,
                                  ClassNhanVatService classNhanVatService,
                                  VatPhamService vatPhamService,
                                  GiaoDichService giaoDichService,
                                  DatabaseHealthService databaseHealthService,
                                  Environment environment,
                                  ObjectProvider<DashboardProvider> dashboardProviders) {
        this.taiKhoanService = taiKhoanService;
        this.nhanVatService = nhanVatService;
        this.classNhanVatService = classNhanVatService;
        this.vatPhamService = vatPhamService;
        this.giaoDichService = giaoDichService;
        this.databaseHealthService = databaseHealthService;
        this.environment = environment;
        this.dashboardProviders = dashboardProviders;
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

        DashboardChartDto accountStatusChart = new DashboardChartDto(Collections.emptyList(), Collections.emptyList());
        DashboardChartDto rarityChart = new DashboardChartDto(Collections.emptyList(), Collections.emptyList());
        DashboardChartDto typeChart = new DashboardChartDto(Collections.emptyList(), Collections.emptyList());
        List<PopularItemDto> topItems = Collections.emptyList();

        if (isMongoConnected) {
            try {
                // Thống kê tài khoản
                long tongTk = taiKhoanService.count();
                long activeTk = taiKhoanService.countByTrangThai("active");
                long inactiveTk = taiKhoanService.countByTrangThai("inactive");
                long bannedTk = taiKhoanService.countByTrangThai("banned");

                stats.setTongSoTaiKhoan(tongTk);
                stats.setTaiKhoanActive(activeTk);
                stats.setTaiKhoanInactive(inactiveTk);
                stats.setTaiKhoanBanned(bannedTk);

                if (tongTk > 0) {
                    accountStatusChart = new DashboardChartDto(
                            List.of("Active", "Inactive", "Banned"),
                            List.of(activeTk, inactiveTk, bannedTk)
                    );
                }

                // Thống kê nhân vật & class
                stats.setTongSoNhanVat(nhanVatService.count());
                stats.setTongSoClass(classNhanVatService.count());

                // Thống kê vật phẩm & giao dịch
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
