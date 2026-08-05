package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.NhanVatDto;

import java.util.List;
import java.util.Optional;

/**
 * Interface service cho nhân vật.
 */
public interface NhanVatService {

    List<NhanVatDto> findAll(int page, int size, String search, String maTaiKhoan,
                              String maClass, String trangThai);

    Optional<NhanVatDto> findByMaNhanVat(String maNhanVat);

    List<NhanVatDto> findByMaTaiKhoan(String maTaiKhoan);

    long count();

    long countByMaTaiKhoan(String maTaiKhoan);

    Optional<NhanVatDto> save(NhanVatDto dto);

    Optional<NhanVatDto> update(String maNhanVat, NhanVatDto dto);

    boolean isDatabaseAvailable();
}
