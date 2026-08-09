package com.nosql.rpgadmin.repository.mongodb;

import com.nosql.rpgadmin.domain.mongodb.ClassNhanVat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClassNhanVatRepository extends MongoRepository<ClassNhanVat, String> {

    Optional<ClassNhanVat> findByMaClass(String maClass);

    Page<ClassNhanVat> findByTrangThai(String trangThai, Pageable pageable);
}
