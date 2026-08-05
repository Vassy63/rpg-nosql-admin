package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.VatPhamDto;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Interface service cho vật phẩm.
 */
public interface VatPhamService {

    List<VatPhamDto> findAll(int page, int size, String search, String loai,
                              String doHiem, String maClass, String trangThai);

    List<VatPhamDto> findAll();

    Optional<VatPhamDto> findByMaVatPham(String maVatPham);

    long count();

    /**
     * Thêm vật phẩm mới. Validation mã trùng, giá âm, tỷ lệ rơi ngoài 0-1.
     */
    Optional<VatPhamDto> save(VatPhamDto dto);

    /**
     * Cập nhật vật phẩm. Không cho sửa maVatPham.
     */
    Optional<VatPhamDto> update(String maVatPham, VatPhamDto dto);

    /**
     * Chuyển trạng thái: active → inactive, inactive → active, locked.
     * Vật phẩm locked không thể active.
     */
    Optional<VatPhamDto> changeStatus(String maVatPham, String newStatus);

    /**
     * Kiểm tra mã trùng.
     */
    boolean existsByMaVatPham(String maVatPham);

    boolean isDatabaseAvailable();

    /**
     * Phân bố theo độ hiếm - dùng cho dashboard.
     * Key: doHiem, Value: số lượng
     */
    Map<String, Long> countByDoHiem();

    /**
     * Tổng số phân trang thực.
     */
    long countWithFilter(String search, String loai, String doHiem, String maClass, String trangThai);
}
