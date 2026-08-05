package com.nosql.rpgadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO cho túi đồ của tài khoản.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TuiDoDto {

    private String id;
    private String maTuiDo;
    private String maTaiKhoan;
    private String tenDangNhap; // để hiển thị
    private List<TuiDoItemDto> items;
    private LocalDateTime capNhatLanCuoi;
    private Integer tongSoVatPham;
    private Integer tongSoDangTrangBi;
}
