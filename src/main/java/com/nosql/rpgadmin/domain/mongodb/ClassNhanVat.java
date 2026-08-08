package com.nosql.rpgadmin.domain.mongodb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Domain model cho collection classnhanvat trong MongoDB.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "classnhanvat")
public class ClassNhanVat {

    private String id;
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
