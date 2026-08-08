package com.nosql.rpgadmin.domain.mongodb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Một mục vật phẩm trong túi đồ.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tuido")
public class TuiDoItem {

    @Id
    private String id;
    private String maTuiDo;
    private String maTaiKhoan;
    private String maVatPham;
    private Integer soLuong;
    private String maNhanVat; // có thể rỗng nếu chưa trang bị
    private Boolean dangTrangBi;
    private LocalDateTime ngayNhan;
    private LocalDateTime capNhatLanCuoi;
    private String ghiChu;
}
