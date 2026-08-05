package com.nosql.rpgadmin.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO cho tài khoản người chơi.
 * Không bao gồm matKhauHash để tránh lộ thông tin.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaiKhoanDto {

    private String id;
    private String maTaiKhoan;

    @NotBlank(message = "Tên đăng nhập không được để trống")
    @Size(min = 3, max = 50, message = "Tên đăng nhập phải từ 3 đến 50 ký tự")
    private String tenDangNhap;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;

    @Builder.Default
    private List<String> role = new ArrayList<>();

    @Builder.Default
    private List<String> quyenTruyCap = new ArrayList<>();

    // matKhauHash không được đưa vào DTO giao diện
    // Chỉ hiển thị "Đã mã hóa"
    @Builder.Default
    private String matKhauMask = "Đã mã hóa";

    @NotBlank(message = "Trạng thái không được để trống")
    @Pattern(regexp = "active|inactive|banned", message = "Trạng thái phải là: active, inactive hoặc banned")
    private String trangThai;

    @Min(value = 1, message = "Giới hạn nhân vật phải ít nhất là 1")
    @Max(value = 2, message = "Giới hạn nhân vật tối đa là 2")
    private Integer gioiHanNhanVat;

    private LocalDateTime ngayTao;
    private LocalDateTime lanDangNhapCuoi;
    private String ghiChu;

    // Số nhân vật hiện tại của tài khoản này
    private Integer soNhanVat;
}
