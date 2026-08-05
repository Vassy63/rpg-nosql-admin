package com.nosql.rpgadmin.repository.mongodb;

import com.nosql.rpgadmin.domain.mongodb.VatPham;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Repository MongoDB cho VatPham.
 * Chỉ active ở profile "docker".
 */
@Profile("docker")
public interface VatPhamRepository extends MongoRepository<VatPham, String> {

    Optional<VatPham> findByMaVatPham(String maVatPham);

    boolean existsByMaVatPham(String maVatPham);

    // Tìm theo tên không phân biệt hoa thường
    List<VatPham> findByTenVatPhamContainingIgnoreCase(String tenVatPham);

    // Lọc theo loai
    Page<VatPham> findByLoai(String loai, Pageable pageable);

    // Lọc theo doHiem
    Page<VatPham> findByDoHiem(String doHiem, Pageable pageable);

    // Lọc theo trangThai
    Page<VatPham> findByTrangThai(String trangThai, Pageable pageable);

    // Lọc theo classSuDung (contains element)
    Page<VatPham> findByClassSuDungContaining(String maClass, Pageable pageable);

    // Tìm kiếm kết hợp (MongoTemplate sẽ xử lý trường hợp phức tạp trong service)
    @Query("{'tenVatPham': {$regex: ?0, $options: 'i'}}")
    Page<VatPham> findByTenVatPhamRegex(String pattern, Pageable pageable);

    // Đếm theo trangThai
    long countByTrangThai(String trangThai);

    // Đếm theo doHiem
    long countByDoHiem(String doHiem);

    // Đếm theo loai
    long countByLoai(String loai);
}
