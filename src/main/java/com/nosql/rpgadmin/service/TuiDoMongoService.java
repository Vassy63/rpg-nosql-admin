package com.nosql.rpgadmin.service;

import com.nosql.rpgadmin.domain.mongodb.NhanVat;
import com.nosql.rpgadmin.domain.mongodb.TaiKhoan;
import com.nosql.rpgadmin.domain.mongodb.TuiDoDocument;
import com.nosql.rpgadmin.domain.mongodb.VatPham;
import com.nosql.rpgadmin.dto.TuiDoDto;
import com.nosql.rpgadmin.dto.TuiDoItemDto;
import com.nosql.rpgadmin.repository.mongodb.NhanVatRepository;
import com.nosql.rpgadmin.repository.mongodb.TaiKhoanRepository;
import com.nosql.rpgadmin.repository.mongodb.TuiDoRepository;
import com.nosql.rpgadmin.repository.mongodb.VatPhamRepository;
import com.nosql.rpgadmin.service.port.TuiDoService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Profile("docker")
public class TuiDoMongoService implements TuiDoService {

    private final TuiDoRepository tuiDoRepository;
    private final VatPhamRepository vatPhamRepository;
    private final NhanVatRepository nhanVatRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    public TuiDoMongoService(TuiDoRepository tuiDoRepository, VatPhamRepository vatPhamRepository,
                             NhanVatRepository nhanVatRepository, TaiKhoanRepository taiKhoanRepository) {
        this.tuiDoRepository = tuiDoRepository;
        this.vatPhamRepository = vatPhamRepository;
        this.nhanVatRepository = nhanVatRepository;
        this.taiKhoanRepository = taiKhoanRepository;
    }

    @Override
    public Optional<TuiDoDto> findByMaTaiKhoan(String maTaiKhoan) {
        // TuiDo JSON là danh sách phẳng, ta query theo maTaiKhoan rồi gom lại
        List<TuiDoDocument> docs = tuiDoRepository.findByMaTaiKhoan(maTaiKhoan);
        
        Optional<TaiKhoan> tk = taiKhoanRepository.findByMaTaiKhoan(maTaiKhoan);
        String tenDangNhap = tk.isPresent() ? tk.get().getTenDangNhap() : maTaiKhoan;

        if (docs.isEmpty()) {
            if (tk.isPresent()) {
                // Có tài khoản nhưng chưa có đồ
                TuiDoDto dto = new TuiDoDto();
                dto.setMaTaiKhoan(maTaiKhoan);
                dto.setTenDangNhap(tenDangNhap);
                dto.setItems(List.of());
                dto.setTongSoVatPham(0);
                dto.setTongSoDangTrangBi(0);
                return Optional.of(dto);
            }
            return Optional.empty();
        }

        List<TuiDoItemDto> itemDtos = docs.stream().map(this::mapToItemDto).collect(Collectors.toList());
        int tongVatPham = itemDtos.stream().mapToInt(TuiDoItemDto::getSoLuong).sum();
        int dangTrangBi = (int) itemDtos.stream().filter(i -> Boolean.TRUE.equals(i.getDangTrangBi())).count();
        
        LocalDateTime lastUpdate = docs.stream()
                .map(TuiDoDocument::getCapNhatLanCuoi)
                .filter(java.util.Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        TuiDoDto dto = TuiDoDto.builder()
                .id(docs.get(0).getId()) // có thể không có ý nghĩa khi gom
                .maTuiDo(docs.get(0).getMaTuiDo())
                .maTaiKhoan(maTaiKhoan)
                .tenDangNhap(tenDangNhap)
                .items(itemDtos)
                .capNhatLanCuoi(lastUpdate)
                .tongSoVatPham(tongVatPham)
                .tongSoDangTrangBi(dangTrangBi)
                .build();
        return Optional.of(dto);
    }

    @Override
    public boolean addItem(String maTaiKhoan, String maVatPham, int soLuong) {
        Optional<TuiDoDocument> existing = tuiDoRepository.findByMaTaiKhoanAndMaVatPham(maTaiKhoan, maVatPham);
        if (existing.isPresent()) {
            TuiDoDocument doc = existing.get();
            doc.setSoLuong(doc.getSoLuong() + soLuong);
            doc.setCapNhatLanCuoi(LocalDateTime.now());
            tuiDoRepository.save(doc);
            return true;
        }

        List<TuiDoDocument> docs = tuiDoRepository.findByMaTaiKhoan(maTaiKhoan);
        String maTuiDo = docs.isEmpty() ? "TD_" + maTaiKhoan : docs.get(0).getMaTuiDo();

        TuiDoDocument newDoc = TuiDoDocument.builder()
                .maTuiDo(maTuiDo)
                .maTaiKhoan(maTaiKhoan)
                .maVatPham(maVatPham)
                .soLuong(soLuong)
                .dangTrangBi(false)
                .ngayNhan(LocalDateTime.now())
                .capNhatLanCuoi(LocalDateTime.now())
                .build();
        tuiDoRepository.save(newDoc);
        return true;
    }

    @Override
    public boolean updateItemQuantity(String maTaiKhoan, String maVatPham, int soLuong) {
        Optional<TuiDoDocument> existing = tuiDoRepository.findByMaTaiKhoanAndMaVatPham(maTaiKhoan, maVatPham);
        if (existing.isPresent()) {
            TuiDoDocument doc = existing.get();
            doc.setSoLuong(soLuong);
            doc.setCapNhatLanCuoi(LocalDateTime.now());
            tuiDoRepository.save(doc);
            return true;
        }
        return false;
    }

    @Override
    public boolean equipItem(String maTaiKhoan, String maVatPham, String maNhanVat) {
        Optional<TuiDoDocument> existing = tuiDoRepository.findByMaTaiKhoanAndMaVatPham(maTaiKhoan, maVatPham);
        if (existing.isPresent()) {
            TuiDoDocument doc = existing.get();
            doc.setMaNhanVat(maNhanVat);
            doc.setDangTrangBi(true);
            doc.setCapNhatLanCuoi(LocalDateTime.now());
            tuiDoRepository.save(doc);
            return true;
        }
        return false;
    }

    @Override
    public boolean unequipItem(String maTaiKhoan, String maVatPham) {
        Optional<TuiDoDocument> existing = tuiDoRepository.findByMaTaiKhoanAndMaVatPham(maTaiKhoan, maVatPham);
        if (existing.isPresent()) {
            TuiDoDocument doc = existing.get();
            doc.setMaNhanVat(null);
            doc.setDangTrangBi(false);
            doc.setCapNhatLanCuoi(LocalDateTime.now());
            tuiDoRepository.save(doc);
            return true;
        }
        return false;
    }

    @Override
    public boolean removeItem(String maTaiKhoan, String maVatPham) {
        tuiDoRepository.deleteByMaTaiKhoanAndMaVatPham(maTaiKhoan, maVatPham);
        return true;
    }

    @Override
    public boolean isDatabaseAvailable() {
        return true;
    }

    private TuiDoItemDto mapToItemDto(TuiDoDocument doc) {
        String tenVatPham = doc.getMaVatPham();
        Optional<VatPham> vpOpt = vatPhamRepository.findByMaVatPham(doc.getMaVatPham());
        if (vpOpt.isPresent()) {
            tenVatPham = vpOpt.get().getTenVatPham();
        }

        String tenNhanVat = doc.getMaNhanVat();
        if (doc.getMaNhanVat() != null && !doc.getMaNhanVat().isEmpty()) {
            Optional<NhanVat> nvOpt = nhanVatRepository.findByMaNhanVat(doc.getMaNhanVat());
            if (nvOpt.isPresent()) {
                tenNhanVat = nvOpt.get().getTenNhanVat();
            }
        }

        return TuiDoItemDto.builder()
                .maVatPham(doc.getMaVatPham())
                .tenVatPham(tenVatPham)
                .soLuong(doc.getSoLuong())
                .maNhanVat(doc.getMaNhanVat())
                .tenNhanVat(tenNhanVat)
                .dangTrangBi(doc.getDangTrangBi())
                .ngayNhan(doc.getNgayNhan())
                .ghiChu(doc.getGhiChu())
                .build();
    }
}
