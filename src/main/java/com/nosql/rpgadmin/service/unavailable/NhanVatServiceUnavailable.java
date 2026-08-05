package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.dto.NhanVatDto;
import com.nosql.rpgadmin.service.port.NhanVatService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Implementation cho profile UI. Không kết nối MongoDB.
 */
@Service
@Profile("ui")
public class NhanVatServiceUnavailable implements NhanVatService {

    @Override
    public List<NhanVatDto> findAll(int page, int size, String search, String maTaiKhoan,
                                     String maClass, String trangThai) {
        return Collections.emptyList();
    }

    @Override
    public Optional<NhanVatDto> findByMaNhanVat(String maNhanVat) {
        return Optional.empty();
    }

    @Override
    public List<NhanVatDto> findByMaTaiKhoan(String maTaiKhoan) {
        return Collections.emptyList();
    }

    @Override
    public long count() {
        return 0L;
    }

    @Override
    public long countByMaTaiKhoan(String maTaiKhoan) {
        return 0L;
    }

    @Override
    public Optional<NhanVatDto> save(NhanVatDto dto) {
        return Optional.empty();
    }

    @Override
    public Optional<NhanVatDto> update(String maNhanVat, NhanVatDto dto) {
        return Optional.empty();
    }

    @Override
    public boolean isDatabaseAvailable() {
        return false;
    }
}
