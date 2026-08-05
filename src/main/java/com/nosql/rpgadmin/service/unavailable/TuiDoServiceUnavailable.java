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
    public boolean isDatabaseAvailable() {
        return false;
    }
}
