package com.nosql.rpgadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO cho giao dịch vật phẩm.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GiaoDichVatPhamDto {

    private String id;
    private String maGiaoDich;
    private String maTaiKhoan;
    private String tenDangNhap; // để hiển thị (nếu có)
    private String maVatPham;
    private String tenVatPham; // để hiển thị (nếu có)
    private String loaiGiaoDich; // purchase | sell | trade | reward | gift
    private String loaiGiaoDichVi; // Tên tiếng Việt
    private Integer soLuong;
    private Double soTien;
    private String donViTien;
    private String trangThai; // success | pending | failed
    private Instant thoiGian;
    private String ghiChu;
}
