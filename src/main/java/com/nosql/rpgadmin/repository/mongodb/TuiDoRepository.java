package com.nosql.rpgadmin.repository.mongodb;

import com.nosql.rpgadmin.domain.mongodb.TuiDoItem;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Profile("docker")
@Repository
public interface TuiDoRepository extends MongoRepository<TuiDoItem, String> {

    List<TuiDoItem> findByMaTaiKhoan(String maTaiKhoan);

    Optional<TuiDoItem> findByMaTaiKhoanAndMaVatPham(String maTaiKhoan, String maVatPham);

    long countByMaTaiKhoan(String maTaiKhoan);
}
