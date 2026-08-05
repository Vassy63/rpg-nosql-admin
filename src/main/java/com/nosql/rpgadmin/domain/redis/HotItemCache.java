package com.nosql.rpgadmin.domain.redis;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Đại diện cho một hot item trong cache Redis.
 * Key pattern: cache:hot_items
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HotItemCache {

    private String maVatPham;
    private String tenVatPham;
    private Long luotXem;
    private Long luotMua;
    private Long luotGiaoDich;
    private Double diemPhoiBien;
    private Long ttlSeconds; // TTL còn lại tính bằng giây
    private LocalDateTime thoiDiemTao;
}
