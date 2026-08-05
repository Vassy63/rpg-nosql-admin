package com.nosql.rpgadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PopularItemDto {
    private String maVatPham;
    private String tenVatPham;
    private long soLanXuatHien;
    private long tongSoLuong;
}
