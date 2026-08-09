package com.nosql.rpgadmin.repository.mongodb;

import com.nosql.rpgadmin.domain.mongodb.TaiKhoan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TaiKhoanRepository extends MongoRepository<TaiKhoan, String> {

    Optional<TaiKhoan> findByMaTaiKhoan(String maTaiKhoan);

    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);

    long countByTrangThai(String trangThai);

    @Query("{ $or: [ { 'maTaiKhoan': { $regex: ?0, $options: 'i' } }, { 'tenDangNhap': { $regex: ?0, $options: 'i' } }, { 'email': { $regex: ?0, $options: 'i' } } ] }")
    Page<TaiKhoan> search(String keyword, Pageable pageable);

    @Query("{ 'trangThai': ?1, $or: [ { 'maTaiKhoan': { $regex: ?0, $options: 'i' } }, { 'tenDangNhap': { $regex: ?0, $options: 'i' } }, { 'email': { $regex: ?0, $options: 'i' } } ] }")
    Page<TaiKhoan> searchAndFilterByTrangThai(String keyword, String trangThai, Pageable pageable);

    Page<TaiKhoan> findByTrangThai(String trangThai, Pageable pageable);
}
