package com.nosql.rpgadmin.service.port;

import com.nosql.rpgadmin.dto.TuiDoDto;

import java.util.Optional;

/**
 * Interface service cho túi đồ.
 */
public interface TuiDoService {

    Optional<TuiDoDto> findByMaTaiKhoan(String maTaiKhoan);

    boolean isDatabaseAvailable();
}
