package com.nosql.rpgadmin.domain.mongodb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Một mục vật phẩm trong túi đồ.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TuiDoItem {

    private String maVatPham;
    private Integer soLuong;
    private String maNhanVat; // có thể rỗng nếu chưa trang bị
    private Boolean dangTrangBi;
    private LocalDateTime ngayNhan;
    private String ghiChu;
}
