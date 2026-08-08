package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.domain.mongodb.TaiKhoan;
import com.nosql.rpgadmin.dto.TaiKhoanDto;
import com.nosql.rpgadmin.repository.mongodb.TaiKhoanRepository;
import com.nosql.rpgadmin.service.port.TaiKhoanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * MongoDB implementation của TaiKhoanService.
 * Chỉ active ở profile "docker".
 */
@Slf4j
@Service
@Profile("docker")
public class TaiKhoanMongoService implements TaiKhoanService {

    private final TaiKhoanRepository taiKhoanRepository;
    private final MongoTemplate mongoTemplate;

    public TaiKhoanMongoService(TaiKhoanRepository taiKhoanRepository, MongoTemplate mongoTemplate) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<TaiKhoanDto> findAll(int page, int size, String search, String trangThai, String sortBy) {
        try {
            Query query = buildQuery(search, trangThai);
            query.skip((long) page * size).limit(size);
            query.with(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, sortBy));
            return mongoTemplate.find(query, TaiKhoan.class).stream().map(this::toDto).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Lỗi tìm TaiKhoan", e);
            return Collections.emptyList();
        }
    }

    @Override
    public Optional<TaiKhoanDto> findByMaTaiKhoan(String maTaiKhoan) {
        try {
            return taiKhoanRepository.findByMaTaiKhoan(maTaiKhoan).map(this::toDto);
        } catch (Exception e) {
            log.error("Lỗi tìm TaiKhoan theo maTaiKhoan={}", maTaiKhoan, e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<TaiKhoanDto> findByTenDangNhap(String tenDangNhap) {
        try {
            return taiKhoanRepository.findByTenDangNhap(tenDangNhap).map(this::toDto);
        } catch (Exception e) {
            log.error("Lỗi tìm TaiKhoan theo tenDangNhap={}", tenDangNhap, e);
            return Optional.empty();
        }
    }

    @Override
    public long count() {
        try {
            return taiKhoanRepository.count();
        } catch (Exception e) {
            log.error("Lỗi đếm TaiKhoan", e);
            return 0L;
        }
    }

    @Override
    public long countByTrangThai(String trangThai) {
        try {
            return taiKhoanRepository.countByTrangThai(trangThai);
        } catch (Exception e) {
            log.error("Lỗi đếm TaiKhoan theo trangThai={}", trangThai, e);
            return 0L;
        }
    }

    @Override
    public Optional<TaiKhoanDto> save(TaiKhoanDto dto) {
        try {
            if (dto.getMaTaiKhoan() != null && taiKhoanRepository.existsByMaTaiKhoan(dto.getMaTaiKhoan())) {
                log.warn("TaiKhoan maTaiKhoan đã tồn tại: {}", dto.getMaTaiKhoan());
                return Optional.empty();
            }
            
            if (dto.getMaTaiKhoan() == null || dto.getMaTaiKhoan().isBlank()) {
                dto.setMaTaiKhoan("TK" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            }
            if (dto.getNgayTao() == null) {
                dto.setNgayTao(java.time.LocalDateTime.now());
            }

            TaiKhoan entity = toEntity(dto);
            TaiKhoan saved = taiKhoanRepository.save(entity);
            return Optional.of(toDto(saved));
        } catch (Exception e) {
            log.error("Lỗi lưu TaiKhoan", e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<TaiKhoanDto> update(String maTaiKhoan, TaiKhoanDto dto) {
        try {
            Optional<TaiKhoan> existing = taiKhoanRepository.findByMaTaiKhoan(maTaiKhoan);
            if (existing.isEmpty()) {
                return Optional.empty();
            }
            TaiKhoan entity = existing.get();
            entity.setTenDangNhap(dto.getTenDangNhap());
            entity.setEmail(dto.getEmail());
            entity.setTrangThai(dto.getTrangThai());
            entity.setGioiHanNhanVat(dto.getGioiHanNhanVat());
            entity.setGhiChu(dto.getGhiChu());
            TaiKhoan saved = taiKhoanRepository.save(entity);
            return Optional.of(toDto(saved));
        } catch (Exception e) {
            log.error("Lỗi cập nhật TaiKhoan maTaiKhoan={}", maTaiKhoan, e);
            return Optional.empty();
        }
    }

    @Override
    public boolean changeStatus(String maTaiKhoan, String trangThai) {
        try {
            Optional<TaiKhoan> existing = taiKhoanRepository.findByMaTaiKhoan(maTaiKhoan);
            if (existing.isEmpty()) {
                return false;
            }
            TaiKhoan entity = existing.get();
            entity.setTrangThai(trangThai);
            taiKhoanRepository.save(entity);
            return true;
        } catch (Exception e) {
            log.error("Lỗi đổi trạng thái TaiKhoan maTaiKhoan={}", maTaiKhoan, e);
            return false;
        }
    }

    @Override
    public boolean updatePassword(String maTaiKhoan, String newPassword) {
        try {
            Optional<TaiKhoan> existing = taiKhoanRepository.findByMaTaiKhoan(maTaiKhoan);
            if (existing.isEmpty()) {
                return false;
            }
            TaiKhoan entity = existing.get();
            entity.setMatKhauHash(newPassword);
            taiKhoanRepository.save(entity);
            return true;
        } catch (Exception e) {
            log.error("Lỗi cập nhật mật khẩu TaiKhoan maTaiKhoan={}", maTaiKhoan, e);
            return false;
        }
    }

    @Override
    public boolean isDatabaseAvailable() {
        try {
            mongoTemplate.getDb().runCommand(new org.bson.Document("ping", 1));
            return true;
        } catch (Exception e) {
            log.warn("MongoDB ping failed for TaiKhoan", e);
            return false;
        }
    }

    private Query buildQuery(String search, String trangThai) {
        org.springframework.data.mongodb.core.query.Criteria criteria = new org.springframework.data.mongodb.core.query.Criteria();
        List<org.springframework.data.mongodb.core.query.Criteria> criteriaList = new java.util.ArrayList<>();
        if (search != null && !search.isBlank()) {
            criteriaList.add(new org.springframework.data.mongodb.core.query.Criteria().orOperator(
                    Criteria.where("maTaiKhoan").regex(search, "i"),
                    Criteria.where("tenDangNhap").regex(search, "i"),
                    Criteria.where("email").regex(search, "i")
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

    private TaiKhoanDto toDto(TaiKhoan entity) {
        return TaiKhoanDto.builder()
                .id(entity.getId())
                .maTaiKhoan(entity.getMaTaiKhoan())
                .tenDangNhap(entity.getTenDangNhap())
                .email(entity.getEmail())
                .trangThai(entity.getTrangThai())
                .gioiHanNhanVat(entity.getGioiHanNhanVat())
                .ngayTao(entity.getNgayTao())
                .lanDangNhapCuoi(entity.getLanDangNhapCuoi())
                .ghiChu(entity.getGhiChu())
                .build();
    }

    private TaiKhoan toEntity(TaiKhoanDto dto) {
        return TaiKhoan.builder()
                .id(dto.getId())
                .maTaiKhoan(dto.getMaTaiKhoan())
                .tenDangNhap(dto.getTenDangNhap())
                .email(dto.getEmail())
                .trangThai(dto.getTrangThai())
                .gioiHanNhanVat(dto.getGioiHanNhanVat())
                .ngayTao(dto.getNgayTao())
                .lanDangNhapCuoi(dto.getLanDangNhapCuoi())
                .ghiChu(dto.getGhiChu())
                .matKhauHash(dto.getMatKhauMask())
                .build();
    }
}
