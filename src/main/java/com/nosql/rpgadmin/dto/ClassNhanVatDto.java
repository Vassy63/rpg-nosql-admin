package com.nosql.rpgadmin.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO cho class nhân vật.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassNhanVatDto {

    private String id;
    private String maClass;

    @NotBlank(message = "Tên class không được để trống")
    @Size(min = 2, max = 50, message = "Tên class phải từ 2 đến 50 ký tự")
    private String tenClass;

    @Size(max = 500, message = "Mô tả không được vượt quá 500 ký tự")
    private String moTa;

    @Min(value = 0, message = "Base HP không được âm")
    private Integer baseHp;

    @Min(value = 0, message = "Base Mana không được âm")
    private Integer baseMana;

    @Min(value = 0, message = "Base Attack không được âm")
    private Integer baseAttack;

    @Min(value = 0, message = "Base Defense không được âm")
    private Integer baseDefense;

    @Min(value = 0, message = "Base Speed không được âm")
    private Integer baseSpeed;

    private List<String> kyNangMacDinh;
    private List<String> loaiVuKhiChoPhep;

    @Pattern(regexp = "active|inactive", message = "Trạng thái phải là: active hoặc inactive")
    private String trangThai;

    // Số nhân vật đang dùng class này
    private Integer soNhanVat;
}
