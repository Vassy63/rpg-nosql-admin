package com.nosql.rpgadmin.domain.mongodb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Domain model cho collection classnhanvat trong MongoDB.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
