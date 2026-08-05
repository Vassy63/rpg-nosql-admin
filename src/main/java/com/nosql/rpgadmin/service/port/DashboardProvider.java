package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.DashboardViewDto;

/**
 * Interface cho các Provider cung cấp dữ liệu cho Dashboard.
 * Giúp DashboardService mở rộng không giới hạn bằng ObjectProvider.
 */
public interface DashboardProvider {
    /**
     * Tích hợp số liệu vào DashboardViewDto
     */
    void populateDashboard(DashboardViewDto dashboardDto);
}
