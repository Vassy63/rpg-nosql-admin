package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.TuiDoDto;

import java.util.Optional;

/**
 * Interface service cho túi đồ.
 */
public interface TuiDoService {

    Optional<TuiDoDto> findByMaTaiKhoan(String maTaiKhoan);

    boolean addItem(String maTaiKhoan, String maVatPham, int soLuong);

    boolean updateItemQuantity(String maTaiKhoan, String maVatPham, int soLuong);

    boolean equipItem(String maTaiKhoan, String maVatPham, String maNhanVat);

    boolean unequipItem(String maTaiKhoan, String maVatPham);

    boolean removeItem(String maTaiKhoan, String maVatPham);

    boolean isDatabaseAvailable();
}
