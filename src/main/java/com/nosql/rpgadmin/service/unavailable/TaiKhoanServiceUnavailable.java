package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.dto.TaiKhoanDto;
import com.nosql.rpgadmin.service.port.TaiKhoanService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Implementation cho profile UI.
 * Không kết nối MongoDB. Trả danh sách rỗng.
 * Không chứa bất kỳ dữ liệu mẫu nào.
 */
@Service
@Profile("ui")
public class TaiKhoanServiceUnavailable implements TaiKhoanService {

    @Override
    public List<TaiKhoanDto> findAll(int page, int size, String search,
                                      String trangThai, String sortBy) {
        return Collections.emptyList();
    }

    @Override
    public Optional<TaiKhoanDto> findByMaTaiKhoan(String maTaiKhoan) {
        return Optional.empty();
    }

    @Override
    public Optional<TaiKhoanDto> findByTenDangNhap(String tenDangNhap) {
        return Optional.empty();
    }

    @Override
    public long count() {
        return 0L;
    }

    @Override
    public long countByTrangThai(String trangThai) {
        return 0L;
    }

    @Override
    public Optional<TaiKhoanDto> save(TaiKhoanDto dto) {
        return Optional.empty();
    }

    @Override
    public Optional<TaiKhoanDto> update(String maTaiKhoan, TaiKhoanDto dto) {
        return Optional.empty();
    }

    @Override
    public boolean changeStatus(String maTaiKhoan, String trangThai) {
        return false;
    }

    @Override
    public boolean updatePassword(String maTaiKhoan, String newPassword) {
        return false;
    }

    @Override
    public boolean isDatabaseAvailable() {
        return false;
    }
}
