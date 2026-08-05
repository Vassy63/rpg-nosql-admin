package com.nosql.rpgadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardViewDto {
    private DashboardStatsDto stats;
    
    // Feature flags
    private boolean accountsImplemented;
    
    // DB Statuses
    private String mongoStatus;
    private String redisStatus;
    private String cassandraStatus;
    private String neo4jStatus;
    private String activeProfile;
    
    // Chart Data
    private DashboardChartDto accountStatusChart;
    private DashboardChartDto itemRarityChart;
    private DashboardChartDto transactionTypeChart;
    private List<PopularItemDto> topItems;
}
