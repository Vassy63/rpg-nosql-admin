package com.nosql.rpgadmin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO Yêu cầu cập nhật/cộng dồn điểm số bảng xếp hạng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScoreUpdateRequest {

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
     * Mã người chơi / ID nhân vật
     */
    @NotBlank(message = "PlayerId không được để trống")
    private String playerId;

    /**
     * Số điểm cập nhật hoặc cộng thêm
     */
    @NotNull(message = "Score không được để trống")
    private Double score;

    /**
     * True nếu là cộng dồn điểm (ZINCRBY), False nếu là ghi đè điểm số trực tiếp (ZADD).
     * Mặc định là true (cộng dồn điểm).
     */
    private boolean increment = true;
}
