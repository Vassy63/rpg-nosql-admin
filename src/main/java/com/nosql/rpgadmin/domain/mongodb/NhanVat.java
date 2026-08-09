package com.nosql.rpgadmin.domain.mongodb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * Domain model cho collection nhanvat trong MongoDB.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "nhanvat")
public class NhanVat {

    @Id
    private String id;

    @Indexed(unique = true)
    private String maNhanVat;

    @Indexed
    private String maTaiKhoan;

    private String tenNhanVat;

    @Indexed
    private String maClass;

    private Integer level;
    private Long exp;
    private Integer hp;
    private Integer mana;
    private Integer attack;
    private Integer defense;
    private Integer speed;
    private String kieuToc;
    private String mauToc;
    private String trangPhuc;
    private List<String> skills;
    private String trangThai; // active | inactive
}
