package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.dto.DashboardChartDto;
import com.nosql.rpgadmin.dto.DashboardStatsDto;
import com.nosql.rpgadmin.dto.DashboardViewDto;
import com.nosql.rpgadmin.service.port.DashboardService;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Implementation cho profile "ui", không truy cập Database thật,
 * trả về dữ liệu rỗng/0.
 */
@Service
@Profile("ui")
public class DashboardServiceUnavailable implements DashboardService {

    private final Environment environment;

    public DashboardServiceUnavailable(Environment environment) {
        this.environment = environment;
    }

    @Override
    public DashboardViewDto getDashboardData() {
        String[] profiles = environment.getActiveProfiles();
        String activeProfile = profiles.length > 0 ? profiles[0] : "ui";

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

        return DashboardViewDto.builder()
                .stats(stats)
                .accountsImplemented(false)
                .mongoStatus("Not configured")
                .redisStatus("Not configured")
                .cassandraStatus("Not configured")
                .neo4jStatus("Not configured")
                .activeProfile(activeProfile)
                .accountStatusChart(new DashboardChartDto(Collections.emptyList(), Collections.emptyList()))
                .itemRarityChart(new DashboardChartDto(Collections.emptyList(), Collections.emptyList()))
                .transactionTypeChart(new DashboardChartDto(Collections.emptyList(), Collections.emptyList()))
                .topItems(Collections.emptyList())
                .build();
    }
}
