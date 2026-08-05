package com.nosql.rpgadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private long tongSoTaiKhoan;
    private long taiKhoanActive;
    private long taiKhoanInactive;
    private long taiKhoanBanned;

    private long tongSoNhanVat;
    private long tongSoClass;

    private long tongSoVatPham;
    private long tongSoGiaoDich;
}
