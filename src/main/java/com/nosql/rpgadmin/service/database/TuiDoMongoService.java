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
            List<TuiDoItem> items = tuiDoRepository.findByMaTaiKhoan(maTaiKhoan);
            if (items == null || items.isEmpty()) {
                return Optional.empty();
            }

            LocalDateTime capNhatLanCuoi = items.stream()
                    .map(TuiDoItem::getCapNhatLanCuoi)
                    .filter(java.util.Objects::nonNull)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);

            String maTuiDo = items.get(0).getMaTuiDo();

            TuiDoDto dto = TuiDoDto.builder()
                    .maTaiKhoan(maTaiKhoan)
                    .maTuiDo(maTuiDo)
                    .items(items.stream().map(this::toItemDto).collect(Collectors.toList()))
                    .capNhatLanCuoi(capNhatLanCuoi)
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
            Optional<TuiDoItem> existing = tuiDoRepository.findByMaTaiKhoanAndMaVatPham(maTaiKhoan, maVatPham);
            if (existing.isPresent()) {
                TuiDoItem item = existing.get();
                item.setSoLuong((item.getSoLuong() == null ? 0 : item.getSoLuong()) + soLuong);
                item.setCapNhatLanCuoi(LocalDateTime.now());
                tuiDoRepository.save(item);
            } else {
                List<TuiDoItem> existingItems = tuiDoRepository.findByMaTaiKhoan(maTaiKhoan);
                String maTuiDo = existingItems.isEmpty() ? "TD_" + maTaiKhoan : existingItems.get(0).getMaTuiDo();
                TuiDoItem item = TuiDoItem.builder()
                        .maTuiDo(maTuiDo)
                        .maTaiKhoan(maTaiKhoan)
                        .maVatPham(maVatPham)
                        .soLuong(soLuong)
                        .dangTrangBi(false)
                        .ngayNhan(LocalDateTime.now())
                        .capNhatLanCuoi(LocalDateTime.now())
                        .build();
                tuiDoRepository.save(item);
            }
            return true;
        } catch (Exception e) {
            log.error("Lỗi thêm item vào TuiDo", e);
            return false;
        }
    }

    @Override
    public boolean updateItemQuantity(String maTaiKhoan, String maVatPham, int soLuong) {
        try {
            Optional<TuiDoItem> existing = tuiDoRepository.findByMaTaiKhoanAndMaVatPham(maTaiKhoan, maVatPham);
            if (existing.isPresent()) {
                TuiDoItem item = existing.get();
                item.setSoLuong(soLuong);
                item.setCapNhatLanCuoi(LocalDateTime.now());
                tuiDoRepository.save(item);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Lỗi cập nhật số lượng item", e);
            return false;
        }
    }

    @Override
    public boolean equipItem(String maTaiKhoan, String maVatPham, String maNhanVat) {
        try {
            Optional<TuiDoItem> existing = tuiDoRepository.findByMaTaiKhoanAndMaVatPham(maTaiKhoan, maVatPham);
            if (existing.isPresent()) {
                TuiDoItem item = existing.get();
                item.setMaNhanVat(maNhanVat);
                item.setDangTrangBi(true);
                item.setCapNhatLanCuoi(LocalDateTime.now());
                tuiDoRepository.save(item);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Lỗi trang bị item", e);
            return false;
        }
    }

    @Override
    public boolean unequipItem(String maTaiKhoan, String maVatPham) {
        try {
            Optional<TuiDoItem> existing = tuiDoRepository.findByMaTaiKhoanAndMaVatPham(maTaiKhoan, maVatPham);
            if (existing.isPresent()) {
                TuiDoItem item = existing.get();
                item.setMaNhanVat(null);
                item.setDangTrangBi(false);
                item.setCapNhatLanCuoi(LocalDateTime.now());
                tuiDoRepository.save(item);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Lỗi gỡ trang bị item", e);
            return false;
        }
    }

    @Override
    public boolean removeItem(String maTaiKhoan, String maVatPham) {
        try {
            Optional<TuiDoItem> existing = tuiDoRepository.findByMaTaiKhoanAndMaVatPham(maTaiKhoan, maVatPham);
            if (existing.isPresent()) {
                tuiDoRepository.delete(existing.get());
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Lỗi xóa item khỏi TuiDo", e);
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
        String tenVatPham = vatPhamRepository.findByMaVatPham(entity.getMaVatPham())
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
