package com.nosql.rpgadmin.repository.mongodb;

import com.nosql.rpgadmin.domain.mongodb.GiaoDichVatPham;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.Optional;

/**
 * Repository MongoDB cho GiaoDichVatPham.
 * Chỉ active ở profile "docker".
 * Giao dịch KHÔNG có chức năng xóa - xem và filter only.
 */
@Profile("docker")
public interface GiaoDichVatPhamRepository extends MongoRepository<GiaoDichVatPham, String> {

    Optional<GiaoDichVatPham> findByMaGiaoDich(String maGiaoDich);

    // Lọc theo tài khoản
    Page<GiaoDichVatPham> findByMaTaiKhoan(String maTaiKhoan, Pageable pageable);

    // Lọc theo vật phẩm
    Page<GiaoDichVatPham> findByMaVatPham(String maVatPham, Pageable pageable);

    // Lọc theo loại giao dịch
    Page<GiaoDichVatPham> findByLoaiGiaoDich(String loaiGiaoDich, Pageable pageable);

    // Lọc theo trạng thái
    Page<GiaoDichVatPham> findByTrangThai(String trangThai, Pageable pageable);

    // Lọc theo khoảng thời gian
    Page<GiaoDichVatPham> findByThoiGianBetween(Instant tuNgay, Instant denNgay, Pageable pageable);

    // Lọc kết hợp maTaiKhoan và khoảng thời gian
    Page<GiaoDichVatPham> findByMaTaiKhoanAndThoiGianBetween(
            String maTaiKhoan, Instant tuNgay, Instant denNgay, Pageable pageable);

    // Đếm theo loại
    long countByLoaiGiaoDich(String loaiGiaoDich);

    // Đếm theo trạng thái
    long countByTrangThai(String trangThai);
}
