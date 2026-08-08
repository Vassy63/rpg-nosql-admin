package com.nosql.rpgadmin.repository.mongodb;

import com.nosql.rpgadmin.domain.mongodb.TaiKhoan;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

/**
 * Repository MongoDB cho TaiKhoan.
 * Chỉ active ở profile "docker".
 */
@Profile("docker")
public interface TaiKhoanRepository extends MongoRepository<TaiKhoan, String> {

    Optional<TaiKhoan> findByMaTaiKhoan(String maTaiKhoan);

    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);

    long countByTrangThai(String trangThai);

    boolean existsByMaTaiKhoan(String maTaiKhoan);
}
