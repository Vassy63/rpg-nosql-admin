package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.domain.mongodb.VatPham;
import com.nosql.rpgadmin.dto.VatPhamDto;
import com.nosql.rpgadmin.repository.mongodb.VatPhamRepository;
import com.nosql.rpgadmin.service.port.VatPhamService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * MongoDB implementation của VatPhamService.
 * Chỉ active ở profile "docker".
 * Không tạo dữ liệu giả. Không thay null thành 0.
 */
@Slf4j
@Service
@Profile("docker")
public class VatPhamMongoService implements VatPhamService {

    private final VatPhamRepository vatPhamRepository;
    private final MongoTemplate mongoTemplate;

    public VatPhamMongoService(VatPhamRepository vatPhamRepository, MongoTemplate mongoTemplate) {
        this.vatPhamRepository = vatPhamRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<VatPhamDto> findAll(int page, int size, String search, String loai,
                                     String doHiem, String maClass, String trangThai) {
        try {
            Query query = buildQuery(search, loai, doHiem, maClass, trangThai);
            long skip = (long) page * size;
            query.skip(skip).limit(size);
            query.with(Sort.by(Sort.Direction.ASC, "maVatPham"));

            List<VatPham> result = mongoTemplate.find(query, VatPham.class);
            return result.stream().map(this::toDto).collect(Collectors.toList());
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database khi tìm kiếm vật phẩm", e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database khi tìm kiếm", e);
        } catch (Exception e) {
            log.error("Lỗi hệ thống khi tìm kiếm vật phẩm", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<VatPhamDto> findAll() {
        try {
            return vatPhamRepository.findAll(Sort.by("maVatPham"))
                    .stream().map(this::toDto).collect(Collectors.toList());
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database lấy toàn bộ vật phẩm", e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database lấy toàn bộ", e);
        } catch (Exception e) {
            log.error("Lỗi lấy toàn bộ vật phẩm", e);
            return Collections.emptyList();
        }
    }

    @Override
    public Optional<VatPhamDto> findByMaVatPham(String maVatPham) {
        try {
            return vatPhamRepository.findByMaVatPham(maVatPham).map(this::toDto);
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database tìm vật phẩm theo mã: {}", maVatPham, e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database tìm theo mã", e);
        } catch (Exception e) {
            log.error("Lỗi tìm vật phẩm theo mã: {}", maVatPham, e);
            return Optional.empty();
        }
    }

    @Override
    public long count() {
        try {
            return vatPhamRepository.count();
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database đếm vật phẩm", e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database đếm vật phẩm", e);
        } catch (Exception e) {
            log.error("Lỗi đếm vật phẩm", e);
            return 0L;
        }
    }

    @Override
    public Optional<VatPhamDto> save(VatPhamDto dto) {
        try {
            // Kiểm tra mã trùng
            if (dto.getMaVatPham() != null && vatPhamRepository.existsByMaVatPham(dto.getMaVatPham())) {
                log.warn("maVatPham đã tồn tại: {}", dto.getMaVatPham());
                return Optional.empty();
            }
            // Validation
            if (dto.getGiaBan() != null && dto.getGiaBan() < 0) {
                log.warn("giaBan âm: {}", dto.getGiaBan());
                return Optional.empty();
            }
            if (dto.getTiLeRoi() != null && (dto.getTiLeRoi() < 0 || dto.getTiLeRoi() > 1)) {
                log.warn("tiLeRoi ngoài 0-1: {}", dto.getTiLeRoi());
                return Optional.empty();
            }

            VatPham entity = toEntity(dto);
            VatPham saved = vatPhamRepository.save(entity);
            return Optional.of(toDto(saved));
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database khi lưu vật phẩm", e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database khi lưu vật phẩm", e);
        } catch (Exception e) {
            log.error("Lỗi lưu vật phẩm", e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<VatPhamDto> update(String maVatPham, VatPhamDto dto) {
        try {
            Optional<VatPham> existing = vatPhamRepository.findByMaVatPham(maVatPham);
            if (existing.isEmpty()) return Optional.empty();

            VatPham entity = existing.get();
            // Không cho phép đổi maVatPham
            entity.setTenVatPham(dto.getTenVatPham());
            entity.setLoai(dto.getLoai());
            entity.setDoHiem(dto.getDoHiem());
            entity.setGiaBan(dto.getGiaBan());
            entity.setTiLeRoi(dto.getTiLeRoi());
            entity.setLevelYeuCau(dto.getLevelYeuCau());
            entity.setAttack(dto.getAttack());
            entity.setDefense(dto.getDefense());
            entity.setMana(dto.getMana());
            entity.setHealHp(dto.getHealHp());
            entity.setCriticalRate(dto.getCriticalRate());
            entity.setClassSuDung(dto.getClassSuDung());
            entity.setTrangThai(dto.getTrangThai());

            VatPham saved = vatPhamRepository.save(entity);
            return Optional.of(toDto(saved));
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database cập nhật vật phẩm: {}", maVatPham, e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database cập nhật vật phẩm", e);
        } catch (Exception e) {
            log.error("Lỗi cập nhật vật phẩm: {}", maVatPham, e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<VatPhamDto> changeStatus(String maVatPham, String newStatus) {
        try {
            Optional<VatPham> existing = vatPhamRepository.findByMaVatPham(maVatPham);
            if (existing.isEmpty()) return Optional.empty();

            VatPham entity = existing.get();
            // Vật phẩm locked không được chuyển về active trực tiếp
            if ("locked".equals(entity.getTrangThai()) && "active".equals(newStatus)) {
                log.warn("Vật phẩm {} đang locked, không thể active trực tiếp.", maVatPham);
                return Optional.empty();
            }
            if (!List.of("active", "inactive", "locked").contains(newStatus)) {
                log.warn("Trạng thái không hợp lệ: {}", newStatus);
                return Optional.empty();
            }
            entity.setTrangThai(newStatus);
            VatPham saved = vatPhamRepository.save(entity);
            return Optional.of(toDto(saved));
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database đổi trạng thái vật phẩm: {}", maVatPham, e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database đổi trạng thái", e);
        } catch (Exception e) {
            log.error("Lỗi đổi trạng thái vật phẩm: {}", maVatPham, e);
            return Optional.empty();
        }
    }

    @Override
    public boolean existsByMaVatPham(String maVatPham) {
        try {
            return vatPhamRepository.existsByMaVatPham(maVatPham);
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database tồn tại vật phẩm", e);
        } catch (Exception e) {
            return false;
        }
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

    @Override
    public Map<String, Long> countByDoHiem() {
        try {
            Map<String, Long> result = new LinkedHashMap<>();
            for (String doHiem : List.of("Common", "Rare", "Epic", "Legendary")) {
                result.put(doHiem, vatPhamRepository.countByDoHiem(doHiem));
            }
            return result;
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database đếm theo độ hiếm", e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database đếm độ hiếm", e);
        } catch (Exception e) {
            log.error("Lỗi đếm theo độ hiếm", e);
            return Collections.emptyMap();
        }
    }

    @Override
    public long countWithFilter(String search, String loai, String doHiem, String maClass, String trangThai) {
        try {
            Query query = buildQuery(search, loai, doHiem, maClass, trangThai);
            return mongoTemplate.count(query, VatPham.class);
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database đếm với filter", e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database đếm filter", e);
        } catch (Exception e) {
            log.error("Lỗi đếm với filter", e);
            return 0L;
        }
    }

    // ==================
    // Private helpers
    // ==================
    private Query buildQuery(String search, String loai, String doHiem, String maClass, String trangThai) {
        Criteria criteria = new Criteria();
        List<Criteria> criteriaList = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            String safeSearch = java.util.regex.Pattern.quote(search.trim());
            criteriaList.add(new Criteria().orOperator(
                    Criteria.where("maVatPham").regex(safeSearch, "i"),
                    Criteria.where("tenVatPham").regex(safeSearch, "i")
            ));
        }
        if (loai != null && !loai.isBlank()) {
            criteriaList.add(Criteria.where("loai").is(loai));
        }
        if (doHiem != null && !doHiem.isBlank()) {
            criteriaList.add(Criteria.where("doHiem").is(doHiem));
        }
        if (maClass != null && !maClass.isBlank()) {
            criteriaList.add(new Criteria().orOperator(
                    Criteria.where("classSuDung").is("ALL"),
                    Criteria.where("classSuDung").is(maClass)
            ));
        }
        if (trangThai != null && !trangThai.isBlank()) {
            criteriaList.add(Criteria.where("trangThai").is(trangThai));
        }

        if (!criteriaList.isEmpty()) {
            criteria = criteria.andOperator(criteriaList.toArray(new Criteria[0]));
        }

        return new Query(criteria);
    }

    /** Chuyển Domain → DTO. Không thay null thành 0. */
    private VatPhamDto toDto(VatPham entity) {
        return VatPhamDto.builder()
                .id(entity.getId())
                .maVatPham(entity.getMaVatPham())
                .tenVatPham(entity.getTenVatPham())
                .loai(entity.getLoai())
                .doHiem(entity.getDoHiem())
                .giaBan(entity.getGiaBan())
                .tiLeRoi(entity.getTiLeRoi())
                .levelYeuCau(entity.getLevelYeuCau())
                .attack(entity.getAttack())
                .defense(entity.getDefense())
                .mana(entity.getMana())
                .healHp(entity.getHealHp())
                .criticalRate(entity.getCriticalRate())
                .classSuDung(entity.getClassSuDung())
                .trangThai(entity.getTrangThai())
                .build();
    }

    /** Chuyển DTO → Domain. */
    private VatPham toEntity(VatPhamDto dto) {
        return VatPham.builder()
                .id(dto.getId())
                .maVatPham(dto.getMaVatPham())
                .tenVatPham(dto.getTenVatPham())
                .loai(dto.getLoai())
                .doHiem(dto.getDoHiem())
                .giaBan(dto.getGiaBan())
                .tiLeRoi(dto.getTiLeRoi())
                .levelYeuCau(dto.getLevelYeuCau())
                .attack(dto.getAttack())
                .defense(dto.getDefense())
                .mana(dto.getMana())
                .healHp(dto.getHealHp())
                .criticalRate(dto.getCriticalRate())
                .classSuDung(dto.getClassSuDung())
                .trangThai(dto.getTrangThai())
                .build();
    }
}
