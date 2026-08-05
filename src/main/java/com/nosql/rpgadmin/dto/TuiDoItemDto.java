package com.nosql.rpgadmin.dto;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO cho từng vật phẩm trong túi đồ.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TuiDoItemDto {

    private String maVatPham;
    private String tenVatPham; // để hiển thị

    @Min(value = 1, message = "Số lượng phải ít nhất là 1")
    private Integer soLuong;

    private String maNhanVat; // có thể rỗng
    private String tenNhanVat; // để hiển thị
    private Boolean dangTrangBi;
    private LocalDateTime ngayNhan;
    private String ghiChu;
}
