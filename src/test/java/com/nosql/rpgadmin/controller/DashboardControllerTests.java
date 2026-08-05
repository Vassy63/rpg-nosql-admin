package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.dto.DashboardStatsDto;
import com.nosql.rpgadmin.dto.DashboardViewDto;
import com.nosql.rpgadmin.service.port.DashboardService;
import com.nosql.rpgadmin.service.port.DatabaseHealthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DashboardController.class)
public class DashboardControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DashboardService dashboardService;

    @MockBean
    private DatabaseHealthService databaseHealthService;

    @Test
    public void testDashboardLayout() throws Exception {
        when(databaseHealthService.getMongoStatus()).thenReturn("Connected");
        when(databaseHealthService.getRedisStatus()).thenReturn("Not configured");
        when(databaseHealthService.getCassandraStatus()).thenReturn("Not configured");
        when(databaseHealthService.getNeo4jStatus()).thenReturn("Not configured");

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard/index"))
                .andExpect(model().attributeExists("mongoStatus"))
                .andExpect(model().attribute("mongoStatus", "Connected"));
    }

    @Test
    public void testDashboardDataApi() throws Exception {
        DashboardStatsDto stats = new DashboardStatsDto();
        stats.setTongSoVatPham(15);
        stats.setTongSoGiaoDich(17);

        DashboardViewDto viewDto = DashboardViewDto.builder()
                .stats(stats)
                .mongoStatus("Connected")
                .topItems(Collections.emptyList())
                .build();

        when(dashboardService.getDashboardData()).thenReturn(viewDto);

        mockMvc.perform(get("/dashboard/data"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.stats.tongSoVatPham").value(15))
                .andExpect(jsonPath("$.stats.tongSoGiaoDich").value(17))
                .andExpect(jsonPath("$.mongoStatus").value("Connected"));
    }
}
