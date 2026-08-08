package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.TaiKhoanDto;

import java.util.List;
import java.util.Optional;

/**
 * Interface service cho tài khoản người chơi.
 * Controller chỉ gọi qua interface này.
 */
public interface TaiKhoanService {

    List<TaiKhoanDto> findAll(int page, int size, String search, String trangThai, String sortBy);

    Optional<TaiKhoanDto> findByMaTaiKhoan(String maTaiKhoan);

    Optional<TaiKhoanDto> findByTenDangNhap(String tenDangNhap);

    long count();

    long countByTrangThai(String trangThai);

    /**
     * Lưu tài khoản mới. Trả về Optional.empty nếu database chưa kết nối.
     */
    Optional<TaiKhoanDto> save(TaiKhoanDto dto);

    /**
     * Cập nhật tài khoản. Trả về Optional.empty nếu database chưa kết nối.
     */
    Optional<TaiKhoanDto> update(String maTaiKhoan, TaiKhoanDto dto);

    /**
     * Đổi trạng thái tài khoản. Trả về false nếu không thực hiện được.
     */
    boolean changeStatus(String maTaiKhoan, String trangThai);

    /**
     * Đổi mật khẩu tài khoản.
     */
    boolean updatePassword(String maTaiKhoan, String newPassword);

    boolean isDatabaseAvailable();
}
