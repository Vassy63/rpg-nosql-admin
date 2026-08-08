package com.nosql.rpgadmin.repository.mongodb;

import com.nosql.rpgadmin.domain.mongodb.NhanVat;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository MongoDB cho NhanVat.
 * Chỉ active ở profile "docker".
 */
@Profile("docker")
public interface NhanVatRepository extends MongoRepository<NhanVat, String> {

    Optional<NhanVat> findByMaNhanVat(String maNhanVat);

    List<NhanVat> findByMaTaiKhoan(String maTaiKhoan);

    long countByMaTaiKhoan(String maTaiKhoan);

    boolean existsByMaNhanVat(String maNhanVat);
}
