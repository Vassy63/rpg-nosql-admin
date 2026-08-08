package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.domain.mongodb.NhanVat;
import com.nosql.rpgadmin.dto.NhanVatDto;
import com.nosql.rpgadmin.repository.mongodb.NhanVatRepository;
import com.nosql.rpgadmin.repository.mongodb.ClassNhanVatRepository;
import com.nosql.rpgadmin.service.port.NhanVatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * MongoDB implementation của NhanVatService.
 * Chỉ active ở profile "docker".
 */
@Slf4j
@Service
@Profile("docker")
public class NhanVatMongoService implements NhanVatService {

    private final NhanVatRepository nhanVatRepository;
    private final MongoTemplate mongoTemplate;
    private final ClassNhanVatRepository classNhanVatRepository;

    public NhanVatMongoService(NhanVatRepository nhanVatRepository, MongoTemplate mongoTemplate, ClassNhanVatRepository classNhanVatRepository) {
        this.nhanVatRepository = nhanVatRepository;
        this.mongoTemplate = mongoTemplate;
        this.classNhanVatRepository = classNhanVatRepository;
    }

    @Override
    public List<NhanVatDto> findAll(int page, int size, String search, String maTaiKhoan, String maClass, String trangThai) {
        try {
            Query query = buildQuery(search, maTaiKhoan, maClass, trangThai);
            query.skip((long) page * size).limit(size);
            query.with(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "maNhanVat"));
            List<NhanVat> result = mongoTemplate.find(query, NhanVat.class);
            return result.stream().map(this::toDto).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Lỗi tìm NhanVat", e);
            return Collections.emptyList();
        }
    }

    @Override
    public Optional<NhanVatDto> findByMaNhanVat(String maNhanVat) {
        try {
            return nhanVatRepository.findByMaNhanVat(maNhanVat).map(this::toDto);
        } catch (Exception e) {
            log.error("Lỗi tìm NhanVat theo maNhanVat={}", maNhanVat, e);
            return Optional.empty();
        }
    }

    @Override
    public List<NhanVatDto> findByMaTaiKhoan(String maTaiKhoan) {
        try {
            return nhanVatRepository.findByMaTaiKhoan(maTaiKhoan).stream().map(this::toDto).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Lỗi tìm NhanVat theo maTaiKhoan={}", maTaiKhoan, e);
            return Collections.emptyList();
        }
    }

    @Override
    public long count() {
        try {
            return nhanVatRepository.count();
        } catch (Exception e) {
            log.error("Lỗi đếm NhanVat", e);
            return 0L;
        }
    }

    @Override
    public long countByMaTaiKhoan(String maTaiKhoan) {
        try {
            return nhanVatRepository.countByMaTaiKhoan(maTaiKhoan);
        } catch (Exception e) {
            log.error("Lỗi đếm NhanVat theo maTaiKhoan={}", maTaiKhoan, e);
            return 0L;
        }
    }

    @Override
    public Optional<NhanVatDto> save(NhanVatDto dto) {
        try {
            if (dto.getMaNhanVat() != null && nhanVatRepository.existsByMaNhanVat(dto.getMaNhanVat())) {
                log.warn("NhanVat maNhanVat đã tồn tại: {}", dto.getMaNhanVat());
                return Optional.empty();
            }
            if (dto.getMaClass() == null || dto.getMaClass().isBlank() || !classNhanVatRepository.existsByMaClass(dto.getMaClass())) {
                log.warn("Class không hợp lệ hoặc không tồn tại: {}", dto.getMaClass());
                return Optional.empty();
            }
            if (dto.getMaNhanVat() == null || dto.getMaNhanVat().isBlank()) {
                dto.setMaNhanVat("NV" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            }
            NhanVat entity = toEntity(dto);
            NhanVat saved = nhanVatRepository.save(entity);
            return Optional.of(toDto(saved));
        } catch (Exception e) {
            log.error("Lỗi lưu NhanVat", e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<NhanVatDto> update(String maNhanVat, NhanVatDto dto) {
        try {
            Optional<NhanVat> existing = nhanVatRepository.findByMaNhanVat(maNhanVat);
            if (existing.isEmpty()) {
                return Optional.empty();
            }
            if (dto.getMaClass() == null || dto.getMaClass().isBlank() || !classNhanVatRepository.existsByMaClass(dto.getMaClass())) {
                log.warn("Class không hợp lệ hoặc không tồn tại: {}", dto.getMaClass());
                return Optional.empty();
            }
            NhanVat entity = existing.get();
            entity.setMaTaiKhoan(dto.getMaTaiKhoan());
            entity.setTenNhanVat(dto.getTenNhanVat());
            entity.setMaClass(dto.getMaClass());
            entity.setLevel(dto.getLevel());
            entity.setExp(dto.getExp());
            entity.setHp(dto.getHp());
            entity.setMana(dto.getMana());
            entity.setAttack(dto.getAttack());
            entity.setDefense(dto.getDefense());
            entity.setSpeed(dto.getSpeed());
            entity.setKieuToc(dto.getKieuToc());
            entity.setMauToc(dto.getMauToc());
            entity.setTrangPhuc(dto.getTrangPhuc());
            entity.setSkills(dto.getSkills());
            entity.setTrangThai(dto.getTrangThai());
            NhanVat saved = nhanVatRepository.save(entity);
            return Optional.of(toDto(saved));
        } catch (Exception e) {
            log.error("Lỗi cập nhật NhanVat maNhanVat={}", maNhanVat, e);
            return Optional.empty();
        }
    }

    @Override
    public boolean isDatabaseAvailable() {
        try {
            mongoTemplate.getDb().runCommand(new org.bson.Document("ping", 1));
            return true;
        } catch (Exception e) {
            log.warn("MongoDB ping failed for NhanVat", e);
            return false;
        }
    }

    private Query buildQuery(String search, String maTaiKhoan, String maClass, String trangThai) {
        List<Criteria> criteriaList = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            criteriaList.add(new Criteria().orOperator(
                    Criteria.where("maNhanVat").regex(search, "i"),
                    Criteria.where("tenNhanVat").regex(search, "i")
            ));
        }
        if (maTaiKhoan != null && !maTaiKhoan.isBlank()) {
            criteriaList.add(Criteria.where("maTaiKhoan").is(maTaiKhoan));
        }
        if (maClass != null && !maClass.isBlank()) {
            criteriaList.add(Criteria.where("maClass").is(maClass));
        }
        if (trangThai != null && !trangThai.isBlank()) {
            criteriaList.add(Criteria.where("trangThai").is(trangThai));
        }
        Query query = new Query();
        if (!criteriaList.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
        }
        return query;
    }

    private NhanVatDto toDto(NhanVat entity) {
        String tenClassHienThi = classNhanVatRepository.findByMaClass(entity.getMaClass())
                .map(c -> c.getTenClass())
                .orElse(entity.getMaClass());

        return NhanVatDto.builder()
                .id(entity.getId())
                .maNhanVat(entity.getMaNhanVat())
                .maTaiKhoan(entity.getMaTaiKhoan())
                .tenNhanVat(entity.getTenNhanVat())
                .maClass(entity.getMaClass())
                .tenClass(tenClassHienThi)
                .level(entity.getLevel())
                .exp(entity.getExp())
                .hp(entity.getHp())
                .mana(entity.getMana())
                .attack(entity.getAttack())
                .defense(entity.getDefense())
                .speed(entity.getSpeed())
                .kieuToc(entity.getKieuToc())
                .mauToc(entity.getMauToc())
                .trangPhuc(entity.getTrangPhuc())
                .skills(entity.getSkills())
                .trangThai(entity.getTrangThai())
                .build();
    }

    private NhanVat toEntity(NhanVatDto dto) {
        return NhanVat.builder()
                .id(dto.getId())
                .maNhanVat(dto.getMaNhanVat())
                .maTaiKhoan(dto.getMaTaiKhoan())
                .tenNhanVat(dto.getTenNhanVat())
                .maClass(dto.getMaClass())
                .level(dto.getLevel())
                .exp(dto.getExp())
                .hp(dto.getHp())
                .mana(dto.getMana())
                .attack(dto.getAttack())
                .defense(dto.getDefense())
                .speed(dto.getSpeed())
                .kieuToc(dto.getKieuToc())
                .mauToc(dto.getMauToc())
                .trangPhuc(dto.getTrangPhuc())
                .skills(dto.getSkills())
                .trangThai(dto.getTrangThai())
                .build();
    }
}
