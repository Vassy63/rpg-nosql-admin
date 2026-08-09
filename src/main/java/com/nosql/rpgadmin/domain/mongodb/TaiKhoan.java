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
 * Domain model cho collection taikhoan trong MongoDB.
 * Các trường được định nghĩa theo file NoSQL_GameRPG_Collections.xlsx.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "taikhoan")
public class TaiKhoan {

    @Id
    private String id;

    @Indexed(unique = true)
    private String maTaiKhoan;

    @Indexed(unique = true)
    private String tenDangNhap;

    private String email;
    // Không hiển thị matKhauHash trên giao diện
    private String matKhauHash;
    private String trangThai; // active | inactive | banned
    private Integer gioiHanNhanVat;
    private LocalDateTime ngayTao;
    private LocalDateTime lanDangNhapCuoi;
    private String ghiChu;
}
