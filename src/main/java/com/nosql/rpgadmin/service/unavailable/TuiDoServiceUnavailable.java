package com.nosql.rpgadmin.service.unavailable;

import com.nosql.rpgadmin.dto.TuiDoDto;
import com.nosql.rpgadmin.service.port.TuiDoService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Implementation cho profile UI. Không kết nối MongoDB.
 */
@Service
@Profile("ui")
public class TuiDoServiceUnavailable implements TuiDoService {

    @Override
    public Optional<TuiDoDto> findByMaTaiKhoan(String maTaiKhoan) {
        return Optional.empty();
    }

    @Override
    public boolean addItem(String maTaiKhoan, String maVatPham, int soLuong) {
        return false;
    }

    @Override
    public boolean updateItemQuantity(String maTaiKhoan, String maVatPham, int soLuong) {
        return false;
    }

    @Override
    public boolean equipItem(String maTaiKhoan, String maVatPham, String maNhanVat) {
        return false;
    }

    @Override
    public boolean unequipItem(String maTaiKhoan, String maVatPham) {
        return false;
    }

    @Override
    public boolean removeItem(String maTaiKhoan, String maVatPham) {
        return false;
    }

    @Override
    public boolean isDatabaseAvailable() {
        return false;
    }
}
