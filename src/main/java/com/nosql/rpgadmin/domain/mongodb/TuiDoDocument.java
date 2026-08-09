package com.nosql.rpgadmin.domain.mongodb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Domain model cho collection tuido trong MongoDB.
 * Phản ánh chính xác cấu trúc phẳng của 19 document JSON thực tế.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tuido")
public class TuiDoDocument {

    @Id
    private String id;

    @Indexed
    private String maTuiDo;

    @Indexed
    private String maTaiKhoan;

    private String maNhanVat;
    
    @Indexed
    private String maVatPham;
    
    private Integer soLuong;
    private Boolean dangTrangBi;
    private LocalDateTime ngayNhan;
    private LocalDateTime capNhatLanCuoi;
    private String ghiChu;
}
