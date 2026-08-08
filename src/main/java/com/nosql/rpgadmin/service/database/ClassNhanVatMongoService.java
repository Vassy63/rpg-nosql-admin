package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.domain.mongodb.ClassNhanVat;
import com.nosql.rpgadmin.dto.ClassNhanVatDto;
import com.nosql.rpgadmin.repository.mongodb.ClassNhanVatRepository;
import com.nosql.rpgadmin.service.port.ClassNhanVatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@Profile("docker")
@RequiredArgsConstructor
public class ClassNhanVatMongoService implements ClassNhanVatService {

    private final ClassNhanVatRepository repository;
    private final MongoTemplate mongoTemplate;

    @Override
    public List<ClassNhanVatDto> findAll(int page, int size, String trangThai) {
        Page<ClassNhanVat> classPage = repository.findAll(PageRequest.of(page, size));
        return classPage.stream()
                .filter(c -> trangThai == null || trangThai.isEmpty() || trangThai.equals(c.getTrangThai()))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ClassNhanVatDto> findByMaClass(String maClass) {
        return repository.findByMaClass(maClass).map(this::toDto);
    }

    @Override
    public Optional<ClassNhanVatDto> save(ClassNhanVatDto dto) {
        if (repository.existsByMaClass(dto.getMaClass()))
            return Optional.empty();
        ClassNhanVat entity = toEntity(dto);
        return Optional.of(toDto(repository.save(entity)));
    }

    @Override
    public Optional<ClassNhanVatDto> update(String maClass, ClassNhanVatDto dto) {
        return repository.findByMaClass(maClass).map(entity -> {
            entity.setTenClass(dto.getTenClass());
            entity.setMoTa(dto.getMoTa());
            entity.setBaseHp(dto.getBaseHp());
            entity.setBaseMana(dto.getBaseMana());
            entity.setBaseAttack(dto.getBaseAttack());
            entity.setBaseDefense(dto.getBaseDefense());
            entity.setBaseSpeed(dto.getBaseSpeed());
            entity.setKyNangMacDinh(dto.getKyNangMacDinh());
            entity.setLoaiVuKhiChoPhep(dto.getLoaiVuKhiChoPhep());
            entity.setTrangThai(dto.getTrangThai());
            return toDto(repository.save(entity));
        });
    }

    @Override
    public boolean delete(String maClass) {
        return repository.findByMaClass(maClass).map(entity -> {
            repository.delete(entity);
            return true;
        }).orElse(false);
    }

    @Override
    public long count() {
        return repository.count();
    }

    @Override
    public boolean isDatabaseAvailable() {
        try {
            mongoTemplate.getDb().runCommand(new org.bson.Document("ping", 1));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private ClassNhanVatDto toDto(ClassNhanVat entity) {
        return ClassNhanVatDto.builder().id(entity.getId()).maClass(entity.getMaClass())
                .tenClass(entity.getTenClass()).moTa(entity.getMoTa()).baseHp(entity.getBaseHp())
                .baseMana(entity.getBaseMana()).baseAttack(entity.getBaseAttack())
                .baseDefense(entity.getBaseDefense()).baseSpeed(entity.getBaseSpeed())
                .kyNangMacDinh(entity.getKyNangMacDinh()).loaiVuKhiChoPhep(entity.getLoaiVuKhiChoPhep())
                .trangThai(entity.getTrangThai()).build();
    }

    private ClassNhanVat toEntity(ClassNhanVatDto dto) {
        return ClassNhanVat.builder().maClass(dto.getMaClass()).tenClass(dto.getTenClass())
                .moTa(dto.getMoTa()).baseHp(dto.getBaseHp()).baseMana(dto.getBaseMana())
                .baseAttack(dto.getBaseAttack()).baseDefense(dto.getBaseDefense())
                .baseSpeed(dto.getBaseSpeed())
                .kyNangMacDinh(dto.getKyNangMacDinh()).loaiVuKhiChoPhep(dto.getLoaiVuKhiChoPhep())
                .trangThai(dto.getTrangThai()).build();
    }

    @Override
    public List<ClassNhanVatDto> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}
