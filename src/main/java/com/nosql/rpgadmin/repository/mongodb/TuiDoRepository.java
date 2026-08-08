package com.nosql.rpgadmin.repository.mongodb;

import com.nosql.rpgadmin.domain.mongodb.TuiDo;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Profile("docker")
@Repository
public interface TuiDoRepository extends MongoRepository<TuiDo, String> {

    Optional<TuiDo> findByMaTaiKhoan(String maTaiKhoan);

    long countByMaTaiKhoan(String maTaiKhoan);
}
