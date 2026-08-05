package com.nosql.rpgadmin.domain.mongodb;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Domain model cho collection giaodichvatpham trong MongoDB.
 * Sử dụng Instant để ánh xạ đúng MongoDB Date.
 * Giao dịch lịch sử KHÔNG được xóa cứng.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "giaodichvatpham")
@CompoundIndexes({
    @CompoundIndex(name = "idx_taikhoan_thoigian",
                   def = "{'maTaiKhoan': 1, 'thoiGian': -1}")
})
public class GiaoDichVatPham {

    @Id
    private String id;

    @Indexed(unique = true, name = "uk_giaodich_maGiaoDich")
    private String maGiaoDich;

    @Indexed
    private String maTaiKhoan;

    @Indexed
    private String maVatPham;

    @Indexed
    private String loaiGiaoDich; // purchase | sell | trade | reward | gift

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    private Integer soLuong;

    @DecimalMin(value = "0.0", message = "Số tiền không được âm")
    private Double soTien;

    private String donViTien;

    @Indexed
    private String trangThai; // success | pending | failed

    /**
     * Thời gian giao dịch - Instant ánh xạ chính xác với MongoDB Date.
     * Index descending để sắp xếp mới nhất trước.
     */
    @Indexed
    private Instant thoiGian;

    private String ghiChu;
}
