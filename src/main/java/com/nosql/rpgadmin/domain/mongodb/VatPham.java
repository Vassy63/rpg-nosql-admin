package com.nosql.rpgadmin.domain.mongodb;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * Domain model cho collection vatpham trong MongoDB.
 * Sử dụng wrapper types (Integer, Double) cho field có thể null.
 * Không dùng primitive để tránh auto-zero cho giá trị rỗng.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "vatpham")
public class VatPham {

    @Id
    private String id;

    @Indexed(unique = true, name = "uk_vatpham_maVatPham")
    private String maVatPham;

    @NotBlank(message = "Tên vật phẩm không được để trống")
    @Indexed
    private String tenVatPham;

    @Indexed
    private String loai;

    @Indexed
    private String doHiem; // Common | Rare | Epic | Legendary

    @DecimalMin(value = "0", message = "Giá bán không được âm")
    private Double giaBan;

    @DecimalMin(value = "0.0", message = "Tỉ lệ rơi không được âm")
    @DecimalMax(value = "1.0", message = "Tỉ lệ rơi không được vượt quá 1.0")
    private Double tiLeRoi; // 0.0 - 1.0

    @Min(value = 0, message = "Level yêu cầu không được âm")
    private Integer levelYeuCau;

    // Các chỉ số - dùng wrapper type để cho phép null
    @Min(value = 0, message = "Attack không được âm")
    private Integer attack;

    @Min(value = 0, message = "Defense không được âm")
    private Integer defense;

    @Min(value = 0, message = "Mana không được âm")
    private Integer mana;

    @Min(value = 0, message = "HealHp không được âm")
    private Integer healHp;

    @DecimalMin(value = "0.0", message = "CriticalRate không được âm")
    private Double criticalRate;

    @Indexed
    private List<String> classSuDung; // ["ALL"] hoặc ["CLS001", "CLS002"]

    @Indexed
    @Pattern(regexp = "active|inactive|locked", message = "Trạng thái phải là: active, inactive hoặc locked")
    private String trangThai; // active | inactive | locked
}
