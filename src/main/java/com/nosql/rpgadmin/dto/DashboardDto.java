package com.nosql.rpgadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO cho dashboard - tổng hợp số liệu.
 * Khi chưa kết nối MongoDB, tất cả giá trị là 0.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDto {

    // Số liệu tài khoản
    private long tongSoTaiKhoan;
    private long taiKhoanActive;
    private long taiKhoanInactive;
    private long taiKhoanBanned;

    // Số liệu nhân vật và class
    private long tongSoNhanVat;
    private long tongSoClass;

    // Số liệu vật phẩm
    private long tongSoVatPham;

    // Số liệu giao dịch
    private long tongSoGiaoDich;

    // Trạng thái kết nối database
    private String mongoStatus;    // Connected | Disconnected | Not configured
    private String redisStatus;
    private String cassandraStatus;
    private String neo4jStatus;

    // Profile đang chạy
    private String activeProfile;
}
