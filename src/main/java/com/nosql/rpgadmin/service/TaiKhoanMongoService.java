package com.nosql.rpgadmin.service;

import com.nosql.rpgadmin.domain.mongodb.TaiKhoan;
import com.nosql.rpgadmin.dto.TaiKhoanDto;
import com.nosql.rpgadmin.repository.mongodb.TaiKhoanRepository;
import com.nosql.rpgadmin.service.port.TaiKhoanService;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Profile("docker")
public class TaiKhoanMongoService implements TaiKhoanService {

    private final TaiKhoanRepository taiKhoanRepository;

    public TaiKhoanMongoService(TaiKhoanRepository taiKhoanRepository) {
        this.taiKhoanRepository = taiKhoanRepository;
    }

    @Override
    public List<TaiKhoanDto> findAll(int page, int size, String search, String trangThai, String sortBy) {
        Sort sort = Sort.by(Sort.Direction.DESC, "ngayTao");
        if (sortBy != null && !sortBy.isEmpty()) {
            String[] parts = sortBy.split(",");
            if (parts.length == 2) {
                sort = Sort.by(Sort.Direction.fromString(parts[1]), parts[0]);
            } else {
                sort = Sort.by(Sort.Direction.ASC, parts[0]);
            }
        }
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<TaiKhoan> result;

        if (search != null && !search.isEmpty()) {
            if (trangThai != null && !trangThai.isEmpty()) {
                result = taiKhoanRepository.searchAndFilterByTrangThai(".*" + search + ".*", trangThai, pageable);
            } else {
                result = taiKhoanRepository.search(".*" + search + ".*", pageable);
            }
        } else {
            if (trangThai != null && !trangThai.isEmpty()) {
                result = taiKhoanRepository.findByTrangThai(trangThai, pageable);
            } else {
                result = taiKhoanRepository.findAll(pageable);
            }
        }

        return result.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public Optional<TaiKhoanDto> findByMaTaiKhoan(String maTaiKhoan) {
        return taiKhoanRepository.findByMaTaiKhoan(maTaiKhoan).map(this::mapToDto);
    }

    @Override
    public Optional<TaiKhoanDto> findByTenDangNhap(String tenDangNhap) {
        return taiKhoanRepository.findByTenDangNhap(tenDangNhap).map(this::mapToDto);
    }

    @Override
    public long count() {
        return taiKhoanRepository.count();
    }

    @Override
    public long countByTrangThai(String trangThai) {
        return taiKhoanRepository.countByTrangThai(trangThai);
    }

    @Override
    public Optional<TaiKhoanDto> save(TaiKhoanDto dto) {
        TaiKhoan taiKhoan = mapToDomain(dto);
        taiKhoan.setNgayTao(LocalDateTime.now());
        if (taiKhoan.getMatKhauHash() == null) {
            taiKhoan.setMatKhauHash("$2a$10$dummyHash");
        }
        TaiKhoan saved = taiKhoanRepository.save(taiKhoan);
        return Optional.of(mapToDto(saved));
    }

    @Override
    public Optional<TaiKhoanDto> update(String maTaiKhoan, TaiKhoanDto dto) {
        Optional<TaiKhoan> existing = taiKhoanRepository.findByMaTaiKhoan(maTaiKhoan);
        if (existing.isPresent()) {
            TaiKhoan taiKhoan = existing.get();
            taiKhoan.setEmail(dto.getEmail());
            taiKhoan.setGioiHanNhanVat(dto.getGioiHanNhanVat());
            taiKhoan.setGhiChu(dto.getGhiChu());
            if (dto.getTrangThai() != null) {
                taiKhoan.setTrangThai(dto.getTrangThai());
            }
            TaiKhoan saved = taiKhoanRepository.save(taiKhoan);
            return Optional.of(mapToDto(saved));
        }
        return Optional.empty();
    }

    @Override
    public boolean changeStatus(String maTaiKhoan, String trangThai) {
        Optional<TaiKhoan> existing = taiKhoanRepository.findByMaTaiKhoan(maTaiKhoan);
        if (existing.isPresent()) {
            TaiKhoan taiKhoan = existing.get();
            taiKhoan.setTrangThai(trangThai);
            taiKhoanRepository.save(taiKhoan);
            return true;
        }
        return false;
    }

    @Override
    public boolean updatePassword(String maTaiKhoan, String newPassword) {
        Optional<TaiKhoan> existing = taiKhoanRepository.findByMaTaiKhoan(maTaiKhoan);
        if (existing.isPresent()) {
            TaiKhoan taiKhoan = existing.get();
            // Trong hệ thống thật sẽ dùng PasswordEncoder, ở đây mock hash
            taiKhoan.setMatKhauHash("$2a$10$hashed_" + newPassword);
            taiKhoanRepository.save(taiKhoan);
            return true;
        }
        return false;
    }

    @Override
    public boolean isDatabaseAvailable() {
        return true;
    }

    private TaiKhoanDto mapToDto(TaiKhoan domain) {
        return TaiKhoanDto.builder()
                .maTaiKhoan(domain.getMaTaiKhoan())
                .tenDangNhap(domain.getTenDangNhap())
                .email(domain.getEmail())
                .trangThai(domain.getTrangThai())
                .gioiHanNhanVat(domain.getGioiHanNhanVat())
                .ngayTao(domain.getNgayTao())
                .lanDangNhapCuoi(domain.getLanDangNhapCuoi())
                .ghiChu(domain.getGhiChu())
                .build();
    }

    private TaiKhoan mapToDomain(TaiKhoanDto dto) {
        return TaiKhoan.builder()
                .maTaiKhoan(dto.getMaTaiKhoan())
                .tenDangNhap(dto.getTenDangNhap())
                .email(dto.getEmail())
                .trangThai(dto.getTrangThai())
                .gioiHanNhanVat(dto.getGioiHanNhanVat())
                .ngayTao(dto.getNgayTao())
                .lanDangNhapCuoi(dto.getLanDangNhapCuoi())
                .ghiChu(dto.getGhiChu())
                .build();
    }
}
