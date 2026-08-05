package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.DashboardViewDto;

/**
 * Interface cung cấp dữ liệu cho trang Dashboard.
 */
public interface DashboardService {
    
    /**
     * Lấy dữ liệu động cho biểu đồ và thẻ thống kê.
     */
    DashboardViewDto getDashboardData();
}
