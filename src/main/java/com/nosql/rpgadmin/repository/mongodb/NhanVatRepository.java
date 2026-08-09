package com.nosql.rpgadmin.repository.mongodb;

import com.nosql.rpgadmin.domain.mongodb.NhanVat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NhanVatRepository extends MongoRepository<NhanVat, String> {

    Optional<NhanVat> findByMaNhanVat(String maNhanVat);

    List<NhanVat> findByMaTaiKhoan(String maTaiKhoan);

    long countByMaTaiKhoan(String maTaiKhoan);

    @Query("{ $and: [ " +
           "  { $or: [ { 'maNhanVat': { $regex: ?0, $options: 'i' } }, { 'tenNhanVat': { $regex: ?0, $options: 'i' } } ] }, " +
           "  { 'maTaiKhoan': { $regex: ?1, $options: 'i' } }, " +
           "  { 'maClass': { $regex: ?2, $options: 'i' } }, " +
           "  { 'trangThai': { $regex: ?3, $options: 'i' } } " +
           "] }")
    Page<NhanVat> search(String keyword, String maTaiKhoan, String maClass, String trangThai, Pageable pageable);
}
