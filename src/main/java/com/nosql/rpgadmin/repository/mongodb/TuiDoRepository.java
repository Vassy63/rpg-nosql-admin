package com.nosql.rpgadmin.repository.mongodb;

import com.nosql.rpgadmin.domain.mongodb.TuiDoDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TuiDoRepository extends MongoRepository<TuiDoDocument, String> {

    List<TuiDoDocument> findByMaTaiKhoan(String maTaiKhoan);

    Optional<TuiDoDocument> findByMaTaiKhoanAndMaVatPham(String maTaiKhoan, String maVatPham);
    
    void deleteByMaTaiKhoanAndMaVatPham(String maTaiKhoan, String maVatPham);
}
