package com.nosql.rpgadmin.repository.mongodb;

import com.nosql.rpgadmin.domain.mongodb.ClassNhanVat;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

@Profile("docker")
public interface ClassNhanVatRepository extends MongoRepository<ClassNhanVat, String> {
    Optional<ClassNhanVat> findByMaClass(String maClass);
    boolean existsByMaClass(String maClass);
}
