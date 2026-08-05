package com.nosql.rpgadmin.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO cho vật phẩm.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VatPhamDto {

    private String id;
    private String maVatPham;

    @NotBlank(message = "Tên vật phẩm không được để trống")
    @Size(min = 2, max = 100, message = "Tên vật phẩm phải từ 2 đến 100 ký tự")
    private String tenVatPham;

    @NotBlank(message = "Loại vật phẩm không được để trống")
    private String loai;

    @Pattern(regexp = "Common|Rare|Epic|Legendary", message = "Độ hiếm phải là: Common, Rare, Epic hoặc Legendary")
    private String doHiem;

    @DecimalMin(value = "0", message = "Giá bán không được âm")
    private Double giaBan;

    @DecimalMin(value = "0.0", message = "Tỉ lệ rơi không được âm")
    @DecimalMax(value = "1.0", message = "Tỉ lệ rơi không được vượt quá 1.0")
    private Double tiLeRoi;

    @Min(value = 0, message = "Level yêu cầu không được âm")
    private Integer levelYeuCau;

    private Integer attack;
    private Integer defense;
    private Integer mana;
    private Integer healHp;
    private Double criticalRate;
    private List<String> classSuDung;

    @Pattern(regexp = "active|inactive|locked", message = "Trạng thái phải là: active, inactive hoặc locked")
    private String trangThai;
}
