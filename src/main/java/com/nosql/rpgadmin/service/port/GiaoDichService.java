package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.GiaoDichVatPhamDto;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Interface service cho giao dịch vật phẩm.
 * Không có chức năng xóa lịch sử.
 */
public interface GiaoDichService {

    /**
     * Lấy danh sách giao dịch có lọc và phân trang.
     * Sắp xếp mới nhất trước.
     */
    List<GiaoDichVatPhamDto> findAll(int page, int size, String search,
                                      String maTaiKhoan, String maVatPham,
                                      String loaiGiaoDich, String trangThai,
                                      LocalDate tuNgay, LocalDate denNgay);

    Optional<GiaoDichVatPhamDto> findByMaGiaoDich(String maGiaoDich);

    long count();

    long countWithFilter(String search, String maTaiKhoan, String maVatPham,
                         String loaiGiaoDich, String trangThai,
                         LocalDate tuNgay, LocalDate denNgay);

    boolean isDatabaseAvailable();

    /**
     * Phân bố giao dịch theo loại - dùng cho dashboard.
     * Key: loaiGiaoDich, Value: số lượng
     */
    java.util.Map<String, Long> countByLoaiGiaoDich();

    /**
     * Top vật phẩm phổ biến trong giao dịch.
     */
    List<com.nosql.rpgadmin.dto.PopularItemDto> getTopItemsInGiaoDich(int limit);
}
