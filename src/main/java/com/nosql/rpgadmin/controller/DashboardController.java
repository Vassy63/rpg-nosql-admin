package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.dto.DashboardViewDto;
import com.nosql.rpgadmin.service.port.DashboardService;
import com.nosql.rpgadmin.service.port.DatabaseHealthService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Controller cho trang Dashboard.
 * Route: /dashboard
 */
@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final DatabaseHealthService databaseHealthService;

    public DashboardController(DashboardService dashboardService, DatabaseHealthService databaseHealthService) {
        this.dashboardService = dashboardService;
        this.databaseHealthService = databaseHealthService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        // Chỉ truyền các tham số ban đầu, frontend sẽ gọi API để lấy dữ liệu động
        model.addAttribute("mongoStatus", databaseHealthService.getMongoStatus());
        model.addAttribute("redisStatus", databaseHealthService.getRedisStatus());
        model.addAttribute("cassandraStatus", databaseHealthService.getCassandraStatus());
        model.addAttribute("neo4jStatus", databaseHealthService.getNeo4jStatus());
        model.addAttribute("pageTitle", "Tổng quan");
        model.addAttribute("activePage", "dashboard");
        return "dashboard/index";
    }

    @GetMapping("/dashboard/data")
    @ResponseBody
    public DashboardViewDto getDashboardData() {
        return dashboardService.getDashboardData();
    }
}
