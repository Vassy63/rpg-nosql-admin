package com.nosql.rpgadmin.service;

import com.nosql.rpgadmin.domain.mongodb.ClassNhanVat;
import com.nosql.rpgadmin.domain.mongodb.NhanVat;
import com.nosql.rpgadmin.dto.NhanVatDto;
import com.nosql.rpgadmin.repository.mongodb.ClassNhanVatRepository;
import com.nosql.rpgadmin.repository.mongodb.NhanVatRepository;
import com.nosql.rpgadmin.service.port.NhanVatService;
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
public class NhanVatMongoService implements NhanVatService {

    private final NhanVatRepository nhanVatRepository;
    private final ClassNhanVatRepository classNhanVatRepository;

    public NhanVatMongoService(NhanVatRepository nhanVatRepository, ClassNhanVatRepository classNhanVatRepository) {
        this.nhanVatRepository = nhanVatRepository;
        this.classNhanVatRepository = classNhanVatRepository;
    }

    @Override
    public List<NhanVatDto> findAll(int page, int size, String search, String maTaiKhoan, String maClass, String trangThai) {
        Pageable pageable = PageRequest.of(page, size);
        String sKeyword = (search != null && !search.isEmpty()) ? ".*" + search + ".*" : ".*";
        String sMaTaiKhoan = (maTaiKhoan != null && !maTaiKhoan.isEmpty()) ? maTaiKhoan : ".*";
        String sMaClass = (maClass != null && !maClass.isEmpty()) ? maClass : ".*";
        String sTrangThai = (trangThai != null && !trangThai.isEmpty()) ? trangThai : ".*";

        Page<NhanVat> result = nhanVatRepository.search(sKeyword, sMaTaiKhoan, sMaClass, sTrangThai, pageable);
        return result.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public Optional<NhanVatDto> findByMaNhanVat(String maNhanVat) {
        return nhanVatRepository.findByMaNhanVat(maNhanVat).map(this::mapToDto);
    }

    @Override
    public List<NhanVatDto> findByMaTaiKhoan(String maTaiKhoan) {
        return nhanVatRepository.findByMaTaiKhoan(maTaiKhoan).stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public long count() {
        return nhanVatRepository.count();
    }

    @Override
    public long countByMaTaiKhoan(String maTaiKhoan) {
        return nhanVatRepository.countByMaTaiKhoan(maTaiKhoan);
    }

    @Override
    public Optional<NhanVatDto> save(NhanVatDto dto) {
        NhanVat nhanVat = mapToDomain(dto);
        NhanVat saved = nhanVatRepository.save(nhanVat);
        return Optional.of(mapToDto(saved));
    }

    @Override
    public Optional<NhanVatDto> update(String maNhanVat, NhanVatDto dto) {
        Optional<NhanVat> existing = nhanVatRepository.findByMaNhanVat(maNhanVat);
        if (existing.isPresent()) {
            NhanVat nhanVat = existing.get();
            nhanVat.setTenNhanVat(dto.getTenNhanVat());
            nhanVat.setMaClass(dto.getMaClass());
            nhanVat.setLevel(dto.getLevel());
            nhanVat.setExp(dto.getExp());
            nhanVat.setTrangThai(dto.getTrangThai());
            NhanVat saved = nhanVatRepository.save(nhanVat);
            return Optional.of(mapToDto(saved));
        }
        return Optional.empty();
    }

    @Override
    public boolean isDatabaseAvailable() {
        return true;
    }

    private NhanVatDto mapToDto(NhanVat domain) {
        String tenClass = domain.getMaClass();
        Optional<ClassNhanVat> classOpt = classNhanVatRepository.findByMaClass(domain.getMaClass());
        if (classOpt.isPresent()) {
            tenClass = classOpt.get().getTenClass();
        }

        return NhanVatDto.builder()
                .maNhanVat(domain.getMaNhanVat())
                .maTaiKhoan(domain.getMaTaiKhoan())
                .tenNhanVat(domain.getTenNhanVat())
                .maClass(domain.getMaClass())
                .tenClass(tenClass)
                .level(domain.getLevel())
                .exp(domain.getExp())
                .trangThai(domain.getTrangThai())
                .build();
    }

    private NhanVat mapToDomain(NhanVatDto dto) {
        return NhanVat.builder()
                .maNhanVat(dto.getMaNhanVat())
                .maTaiKhoan(dto.getMaTaiKhoan())
                .tenNhanVat(dto.getTenNhanVat())
                .maClass(dto.getMaClass())
                .level(dto.getLevel())
                .exp(dto.getExp())
                .trangThai(dto.getTrangThai())
                .build();
    }
}
