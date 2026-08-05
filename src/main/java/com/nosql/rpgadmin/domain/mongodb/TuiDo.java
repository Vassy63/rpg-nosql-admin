package com.nosql.rpgadmin.domain.mongodb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Domain model cho collection tuido trong MongoDB.
 * Mỗi document đại diện cho túi đồ của một tài khoản,
 * chứa danh sách items.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TuiDo {

    private String id;
    private String maTuiDo;
    private String maTaiKhoan;
    private List<TuiDoItem> items;
    private LocalDateTime capNhatLanCuoi;
}
