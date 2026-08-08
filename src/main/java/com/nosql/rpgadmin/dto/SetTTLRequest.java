package com.nosql.rpgadmin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO Yêu cầu cài đặt thời gian hết hạn (TTL) cho Mùa giải Bảng xếp hạng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SetTTLRequest {

    /**
     * Loại bảng xếp hạng: "boss" hoặc "recharge"
     */
    @NotBlank(message = "Loại bảng xếp hạng không được để trống")
    private String type;

    /**
     * Mùa giải: ví dụ "season_1"
     */
    @NotBlank(message = "Season không được để trống")
    private String season;

    /**
     * Thời gian hết hạn (tính theo số ngày)
     */
    @NotNull(message = "TimeoutInDays không được để trống")
    @Min(value = 1, message = "Thời gian hết hạn tối thiểu 1 ngày")
    private Long timeoutInDays;
}
