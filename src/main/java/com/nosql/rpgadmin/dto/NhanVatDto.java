package com.nosql.rpgadmin.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO cho nhân vật người chơi.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NhanVatDto {

    private String id;
    private String maNhanVat;

    @NotBlank(message = "Mã tài khoản không được để trống")
    private String maTaiKhoan;

    @NotBlank(message = "Tên nhân vật không được để trống")
    @Size(min = 2, max = 50, message = "Tên nhân vật phải từ 2 đến 50 ký tự")
    private String tenNhanVat;

    @NotBlank(message = "Mã class không được để trống")
    private String maClass;

    @Min(value = 1, message = "Level phải ít nhất là 1")
    private Integer level;

    @Min(value = 0, message = "EXP không được âm")
    private Long exp;

    @Min(value = 0, message = "HP không được âm")
    private Integer hp;

    @Min(value = 0, message = "Mana không được âm")
    private Integer mana;

    @Min(value = 0, message = "Attack không được âm")
    private Integer attack;

    @Min(value = 0, message = "Defense không được âm")
    private Integer defense;

    @Min(value = 0, message = "Speed không được âm")
    private Integer speed;

    private String kieuToc;
    private String mauToc;
    private String trangPhuc;
    private List<String> skills;

    @Pattern(regexp = "active|inactive", message = "Trạng thái phải là: active hoặc inactive")
    private String trangThai;

    // Tên class để hiển thị
    private String tenClass;
    // Tên tài khoản để hiển thị
    private String tenDangNhap;
}
