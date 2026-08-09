package com.nosql.rpgadmin.service;

import com.nosql.rpgadmin.domain.mongodb.ClassNhanVat;
import com.nosql.rpgadmin.dto.ClassNhanVatDto;
import com.nosql.rpgadmin.repository.mongodb.ClassNhanVatRepository;
import com.nosql.rpgadmin.service.port.ClassNhanVatService;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Profile("docker")
public class ClassNhanVatMongoService implements ClassNhanVatService {

    private final ClassNhanVatRepository classNhanVatRepository;

    public ClassNhanVatMongoService(ClassNhanVatRepository classNhanVatRepository) {
        this.classNhanVatRepository = classNhanVatRepository;
    }

    @Override
    public List<ClassNhanVatDto> findAll(int page, int size, String trangThai) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ClassNhanVat> result;
        if (trangThai != null && !trangThai.isEmpty()) {
            result = classNhanVatRepository.findByTrangThai(trangThai, pageable);
        } else {
            result = classNhanVatRepository.findAll(pageable);
        }
        return result.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public List<ClassNhanVatDto> findAll() {
        return classNhanVatRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public Optional<ClassNhanVatDto> findByMaClass(String maClass) {
        return classNhanVatRepository.findByMaClass(maClass).map(this::mapToDto);
    }

    @Override
    public long count() {
        return classNhanVatRepository.count();
    }

    @Override
    public Optional<ClassNhanVatDto> save(ClassNhanVatDto dto) {
        ClassNhanVat classNhanVat = mapToDomain(dto);
        ClassNhanVat saved = classNhanVatRepository.save(classNhanVat);
        return Optional.of(mapToDto(saved));
    }

    @Override
    public Optional<ClassNhanVatDto> update(String maClass, ClassNhanVatDto dto) {
        Optional<ClassNhanVat> existing = classNhanVatRepository.findByMaClass(maClass);
        if (existing.isPresent()) {
            ClassNhanVat classNhanVat = existing.get();
            classNhanVat.setTenClass(dto.getTenClass());
            classNhanVat.setMoTa(dto.getMoTa());
            classNhanVat.setTrangThai(dto.getTrangThai());
            ClassNhanVat saved = classNhanVatRepository.save(classNhanVat);
            return Optional.of(mapToDto(saved));
        }
        return Optional.empty();
    }

    @Override
    public boolean isDatabaseAvailable() {
        return true;
    }

    private ClassNhanVatDto mapToDto(ClassNhanVat domain) {
        return ClassNhanVatDto.builder()
                .maClass(domain.getMaClass())
                .tenClass(domain.getTenClass())
                .moTa(domain.getMoTa())
                .baseHp(domain.getBaseHp())
                .baseMana(domain.getBaseMana())
                .baseAttack(domain.getBaseAttack())
                .baseDefense(domain.getBaseDefense())
                .baseSpeed(domain.getBaseSpeed())
                .trangThai(domain.getTrangThai())
                .build();
    }

    private ClassNhanVat mapToDomain(ClassNhanVatDto dto) {
        return ClassNhanVat.builder()
                .maClass(dto.getMaClass())
                .tenClass(dto.getTenClass())
                .moTa(dto.getMoTa())
                .baseHp(dto.getBaseHp())
                .baseMana(dto.getBaseMana())
                .baseAttack(dto.getBaseAttack())
                .baseDefense(dto.getBaseDefense())
                .baseSpeed(dto.getBaseSpeed())
                .trangThai(dto.getTrangThai())
                .build();
    }
}
