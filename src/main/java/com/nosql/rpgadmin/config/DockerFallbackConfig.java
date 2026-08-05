package com.nosql.rpgadmin.config;

import com.nosql.rpgadmin.service.unavailable.*;
import com.nosql.rpgadmin.service.port.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Cấu hình fallback cho profile "docker" trong giai đoạn 2.
 * Cung cấp các implementation NotConfigured/Unavailable cho các service 
 * thuộc phạm vi người thứ 1 hoặc sử dụng Redis/Cassandra/Neo4j.
 * Chỉ tạo Bean khi chưa có implementation thật (tránh xung đột sau này).
 */
@Configuration
@Profile("docker")
public class DockerFallbackConfig {

    @Bean
    @ConditionalOnMissingBean(HotItemCacheService.class)
    public HotItemCacheService hotItemCacheService() {
        return new HotItemCacheServiceUnavailable();
    }

    @Bean
    @ConditionalOnMissingBean(LeaderboardService.class)
    public LeaderboardService leaderboardService() {
        return new LeaderboardServiceUnavailable();
    }

    @Bean
    @ConditionalOnMissingBean(PlayerActivityLogService.class)
    public PlayerActivityLogService playerActivityLogService() {
        return new PlayerActivityLogServiceUnavailable();
    }

    @Bean
    @ConditionalOnMissingBean(SocialGraphService.class)
    public SocialGraphService socialGraphService() {
        return new SocialGraphServiceUnavailable();
    }

    @Bean
    @ConditionalOnMissingBean(RecommendationService.class)
    public RecommendationService recommendationService() {
        return new RecommendationServiceUnavailable();
    }

    @Bean
    @ConditionalOnMissingBean(TaiKhoanService.class)
    public TaiKhoanService taiKhoanService() {
        return new TaiKhoanServiceUnavailable();
    }

    @Bean
    @ConditionalOnMissingBean(NhanVatService.class)
    public NhanVatService nhanVatService() {
        return new NhanVatServiceUnavailable();
    }

    @Bean
    @ConditionalOnMissingBean(ClassNhanVatService.class)
    public ClassNhanVatService classNhanVatService() {
        return new ClassNhanVatServiceUnavailable();
    }

    @Bean
    @ConditionalOnMissingBean(TuiDoService.class)
    public TuiDoService tuiDoService() {
        return new TuiDoServiceUnavailable();
    }
}
