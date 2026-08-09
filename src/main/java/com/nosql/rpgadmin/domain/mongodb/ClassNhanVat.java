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
 * Domain model cho collection classnhanvat trong MongoDB.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "classnhanvat")
public class ClassNhanVat {

    @Id
    private String id;

    @Indexed(unique = true)
    private String maClass;

    private String tenClass;
    private String moTa;
    private Integer baseHp;
    private Integer baseMana;
    private Integer baseAttack;
    private Integer baseDefense;
    private Integer baseSpeed;
    private List<String> kyNangMacDinh;
    private List<String> loaiVuKhiChoPhep;
    private String trangThai; // active | inactive
}
