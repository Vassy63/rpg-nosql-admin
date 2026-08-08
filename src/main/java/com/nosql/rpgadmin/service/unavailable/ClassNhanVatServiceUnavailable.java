package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.dto.ClassNhanVatDto;
import com.nosql.rpgadmin.service.port.ClassNhanVatService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Implementation cho profile UI. Không kết nối MongoDB.
 */
@Service
@Profile("ui")
public class ClassNhanVatServiceUnavailable implements ClassNhanVatService {

    @Override
    public List<ClassNhanVatDto> findAll(int page, int size, String trangThai) {
        return Collections.emptyList();
    }

    // @Override
    // public List<ClassNhanVatDto> findAll() {
    // return Collections.emptyList();
    // }
    @Override
    public List<ClassNhanVatDto> findAll() {
        return List.of();
    }

    @Override
    public Optional<ClassNhanVatDto> findByMaClass(String maClass) {
        return Optional.empty();
    }

    @Override
    public long count() {
        return 0L;
    }

    @Override
    public Optional<ClassNhanVatDto> save(ClassNhanVatDto dto) {
        return Optional.empty();
    }

    @Override
    public Optional<ClassNhanVatDto> update(String maClass, ClassNhanVatDto dto) {
        return Optional.empty();
    }

    @Override
    public boolean isDatabaseAvailable() {
        return false;
    }

    @Override
    public boolean delete(String maClass) {
        return false;
    }

}
