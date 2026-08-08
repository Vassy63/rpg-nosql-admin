package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.ClassNhanVatDto;

import java.util.List;
import java.util.Optional;

/**
 * Interface service cho class nhân vật.
 */
public interface ClassNhanVatService {

    List<ClassNhanVatDto> findAll();

    List<ClassNhanVatDto> findAll(int page, int size, String trangThai);

    Optional<ClassNhanVatDto> findByMaClass(String maClass);

    long count();

    Optional<ClassNhanVatDto> save(ClassNhanVatDto dto);

    Optional<ClassNhanVatDto> update(String maClass, ClassNhanVatDto dto);

    boolean delete(String maClass);

    boolean isDatabaseAvailable();
}