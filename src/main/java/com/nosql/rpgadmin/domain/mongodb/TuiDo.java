package com.nosql.rpgadmin.domain.mongodb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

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
@Document(collection = "tuido")
public class TuiDo {

    @Id
    private String id;

    private String maTuiDo;

    @Indexed
    private String maTaiKhoan;

    private List<TuiDoItem> items;
    private LocalDateTime capNhatLanCuoi;
}
