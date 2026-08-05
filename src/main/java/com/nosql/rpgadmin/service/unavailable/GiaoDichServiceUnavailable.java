package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.dto.GiaoDichVatPhamDto;
import com.nosql.rpgadmin.service.port.GiaoDichService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation cho profile UI. Không kết nối MongoDB.
 */
@Service
@Profile("ui")
public class GiaoDichServiceUnavailable implements GiaoDichService {

    @Override
    public List<GiaoDichVatPhamDto> findAll(int page, int size, String search,
                                             String maTaiKhoan, String maVatPham,
                                             String loaiGiaoDich, String trangThai,
                                             LocalDate tuNgay, LocalDate denNgay) {
        return Collections.emptyList();
    }

    @Override
    public Optional<GiaoDichVatPhamDto> findByMaGiaoDich(String maGiaoDich) {
        return Optional.empty();
    }

    @Override
    public long count() {
        return 0L;
    }

    @Override
    public long countWithFilter(String search, String maTaiKhoan, String maVatPham,
                              String loaiGiaoDich, String trangThai,
                              LocalDate tuNgay, LocalDate denNgay) {
        return 0L;
    }

    @Override
    public boolean isDatabaseAvailable() {
        return false;
    }

    @Override
    public Map<String, Long> countByLoaiGiaoDich() {
        return Collections.emptyMap();
    }

    @Override
    public java.util.List<com.nosql.rpgadmin.dto.PopularItemDto> getTopItemsInGiaoDich(int limit) {
        return java.util.Collections.emptyList();
    }
}
