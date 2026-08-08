package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.domain.mongodb.TuiDo;
import com.nosql.rpgadmin.domain.mongodb.TuiDoItem;
import com.nosql.rpgadmin.dto.TuiDoDto;
import com.nosql.rpgadmin.dto.TuiDoItemDto;
import com.nosql.rpgadmin.repository.mongodb.TuiDoRepository;
import com.nosql.rpgadmin.repository.mongodb.VatPhamRepository;
import com.nosql.rpgadmin.repository.mongodb.NhanVatRepository;
import com.nosql.rpgadmin.service.port.TuiDoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * MongoDB implementation của TuiDoService.
 * Chỉ active ở profile "docker".
 */
@Slf4j
@Service
@Profile("docker")
public class TuiDoMongoService implements TuiDoService {

    private final TuiDoRepository tuiDoRepository;
    private final MongoTemplate mongoTemplate;
    private final VatPhamRepository vatPhamRepository;
    private final NhanVatRepository nhanVatRepository;

    public TuiDoMongoService(TuiDoRepository tuiDoRepository, MongoTemplate mongoTemplate, VatPhamRepository vatPhamRepository, NhanVatRepository nhanVatRepository) {
        this.tuiDoRepository = tuiDoRepository;
        this.mongoTemplate = mongoTemplate;
        this.vatPhamRepository = vatPhamRepository;
        this.nhanVatRepository = nhanVatRepository;
    }

    @Override
    public Optional<TuiDoDto> findByMaTaiKhoan(String maTaiKhoan) {
        try {
            Optional<TuiDo> optTuiDo = tuiDoRepository.findByMaTaiKhoan(maTaiKhoan);
            if (optTuiDo.isEmpty() || optTuiDo.get().getItems() == null || optTuiDo.get().getItems().isEmpty()) {
                return Optional.empty();
            }
            TuiDo tuiDo = optTuiDo.get();
            List<TuiDoItem> items = tuiDo.getItems();
            
            TuiDoDto dto = TuiDoDto.builder()
                    .maTaiKhoan(maTaiKhoan)
                    .items(items.stream().map(this::toItemDto).collect(Collectors.toList()))
                    .capNhatLanCuoi(tuiDo.getCapNhatLanCuoi())
                    .tongSoVatPham(items.stream().mapToInt(i -> i.getSoLuong() == null ? 0 : i.getSoLuong()).sum())
                    .tongSoDangTrangBi((int) items.stream().filter(i -> Boolean.TRUE.equals(i.getDangTrangBi())).count())
                    .build();
            return Optional.of(dto);
        } catch (Exception e) {
            log.error("Lỗi tìm TuiDo theo maTaiKhoan={}", maTaiKhoan, e);
            return Optional.empty();
        }
    }

    @Override
    public boolean addItem(String maTaiKhoan, String maVatPham, int soLuong) {
        try {
            TuiDo tuiDo = tuiDoRepository.findByMaTaiKhoan(maTaiKhoan).orElse(new TuiDo());
            if (tuiDo.getMaTaiKhoan() == null) {
                tuiDo.setMaTaiKhoan(maTaiKhoan);
                tuiDo.setItems(new java.util.ArrayList<>());
            }
            if (tuiDo.getItems() == null) {
                tuiDo.setItems(new java.util.ArrayList<>());
            }

            Optional<TuiDoItem> existing = tuiDo.getItems().stream().filter(i -> i.getMaVatPham().equals(maVatPham)).findFirst();
            if (existing.isPresent()) {
                existing.get().setSoLuong((existing.get().getSoLuong() == null ? 0 : existing.get().getSoLuong()) + soLuong);
                existing.get().setCapNhatLanCuoi(LocalDateTime.now());
            } else {
                TuiDoItem item = TuiDoItem.builder()
                        .maTaiKhoan(maTaiKhoan)
                        .maVatPham(maVatPham)
                        .soLuong(soLuong)
                        .dangTrangBi(false)
                        .ngayNhan(LocalDateTime.now())
                        .capNhatLanCuoi(LocalDateTime.now())
                        .build();
                tuiDo.getItems().add(item);
            }
            tuiDo.setCapNhatLanCuoi(LocalDateTime.now());
            tuiDoRepository.save(tuiDo);
            return true;
        } catch (Exception e) {
            log.error("Lỗi thêm item vào TuiDo", e);
            return false;
        }
    }

    @Override
    public boolean updateItemQuantity(String maTaiKhoan, String maVatPham, int soLuong) {
        try {
            Optional<TuiDo> optTuiDo = tuiDoRepository.findByMaTaiKhoan(maTaiKhoan);
            if (optTuiDo.isEmpty() || optTuiDo.get().getItems() == null) return false;
            
            TuiDo tuiDo = optTuiDo.get();
            Optional<TuiDoItem> existing = tuiDo.getItems().stream().filter(i -> i.getMaVatPham().equals(maVatPham)).findFirst();
            if (existing.isPresent()) {
                existing.get().setSoLuong(soLuong);
                existing.get().setCapNhatLanCuoi(LocalDateTime.now());
                tuiDo.setCapNhatLanCuoi(LocalDateTime.now());
                tuiDoRepository.save(tuiDo);
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean equipItem(String maTaiKhoan, String maVatPham, String maNhanVat) {
        try {
            Optional<TuiDo> optTuiDo = tuiDoRepository.findByMaTaiKhoan(maTaiKhoan);
            if (optTuiDo.isEmpty() || optTuiDo.get().getItems() == null) return false;
            
            TuiDo tuiDo = optTuiDo.get();
            Optional<TuiDoItem> existing = tuiDo.getItems().stream().filter(i -> i.getMaVatPham().equals(maVatPham)).findFirst();
            if (existing.isPresent()) {
                existing.get().setMaNhanVat(maNhanVat);
                existing.get().setDangTrangBi(true);
                existing.get().setCapNhatLanCuoi(LocalDateTime.now());
                tuiDo.setCapNhatLanCuoi(LocalDateTime.now());
                tuiDoRepository.save(tuiDo);
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean unequipItem(String maTaiKhoan, String maVatPham) {
        try {
            Optional<TuiDo> optTuiDo = tuiDoRepository.findByMaTaiKhoan(maTaiKhoan);
            if (optTuiDo.isEmpty() || optTuiDo.get().getItems() == null) return false;
            
            TuiDo tuiDo = optTuiDo.get();
            Optional<TuiDoItem> existing = tuiDo.getItems().stream().filter(i -> i.getMaVatPham().equals(maVatPham)).findFirst();
            if (existing.isPresent()) {
                existing.get().setMaNhanVat(null);
                existing.get().setDangTrangBi(false);
                existing.get().setCapNhatLanCuoi(LocalDateTime.now());
                tuiDo.setCapNhatLanCuoi(LocalDateTime.now());
                tuiDoRepository.save(tuiDo);
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean removeItem(String maTaiKhoan, String maVatPham) {
        try {
            Optional<TuiDo> optTuiDo = tuiDoRepository.findByMaTaiKhoan(maTaiKhoan);
            if (optTuiDo.isEmpty() || optTuiDo.get().getItems() == null) return false;
            
            TuiDo tuiDo = optTuiDo.get();
            boolean removed = tuiDo.getItems().removeIf(i -> i.getMaVatPham().equals(maVatPham));
            if (removed) {
                tuiDo.setCapNhatLanCuoi(LocalDateTime.now());
                tuiDoRepository.save(tuiDo);
                return true;
            }
            return false;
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
            log.warn("MongoDB ping failed for TuiDo", e);
            return false;
        }
    }

    private TuiDoItemDto toItemDto(TuiDoItem entity) {
        String tenVatPham = vatPhamRepository.findById(entity.getMaVatPham())
                .map(vp -> vp.getTenVatPham())
                .orElse(entity.getMaVatPham());
                
        String tenNhanVat = null;
        if (entity.getMaNhanVat() != null) {
            tenNhanVat = nhanVatRepository.findByMaNhanVat(entity.getMaNhanVat())
                    .map(nv -> nv.getTenNhanVat())
                    .orElse(entity.getMaNhanVat());
        }

        return TuiDoItemDto.builder()
                .maVatPham(entity.getMaVatPham())
                .tenVatPham(tenVatPham)
                .soLuong(entity.getSoLuong())
                .maNhanVat(entity.getMaNhanVat())
                .tenNhanVat(tenNhanVat)
                .dangTrangBi(entity.getDangTrangBi())
                .ngayNhan(entity.getNgayNhan())
                .ghiChu(entity.getGhiChu())
                .build();
    }
}
