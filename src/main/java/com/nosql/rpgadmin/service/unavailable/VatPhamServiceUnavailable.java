package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.dto.VatPhamDto;
import com.nosql.rpgadmin.service.port.VatPhamService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation cho profile UI. Không kết nối MongoDB.
 * Trả danh sách rỗng, từ chối thao tác ghi.
 */
@Service
@Profile("ui")
public class VatPhamServiceUnavailable implements VatPhamService {

    @Override
    public List<VatPhamDto> findAll(int page, int size, String search, String loai,
                                     String doHiem, String maClass, String trangThai) {
        return Collections.emptyList();
    }

    @Override
    public List<VatPhamDto> findAll() {
        return Collections.emptyList();
    }

    @Override
    public Optional<VatPhamDto> findByMaVatPham(String maVatPham) {
        return Optional.empty();
    }

    @Override
    public long count() {
        return 0L;
    }

    @Override
    public Optional<VatPhamDto> save(VatPhamDto dto) {
        return Optional.empty();
    }

    @Override
    public Optional<VatPhamDto> update(String maVatPham, VatPhamDto dto) {
        return Optional.empty();
    }

    @Override
    public Optional<VatPhamDto> changeStatus(String maVatPham, String newStatus) {
        return Optional.empty();
    }

    @Override
    public boolean existsByMaVatPham(String maVatPham) {
        return false;
    }

    @Override
    public boolean isDatabaseAvailable() {
        return false;
    }

    @Override
    public Map<String, Long> countByDoHiem() {
        return Collections.emptyMap();
    }

    @Override
    public long countWithFilter(String search, String loai, String doHiem, String maClass, String trangThai) {
        return 0L;
    }
}
