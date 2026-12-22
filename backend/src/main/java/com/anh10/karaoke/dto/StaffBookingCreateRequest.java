package com.anh10.karaoke.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO Nhân viên lập phiếu đặt phòng trực tiếp tại quầy / điện thoại (MH07 - Tab 1).
 */
@Getter
@Setter
public class StaffBookingCreateRequest {

    @NotBlank(message = "Vui lòng chọn phòng.")
    private String maPhong;

    @NotNull(message = "Vui lòng chọn ngày hát.")
    private LocalDate ngayHat;

    @NotNull(message = "Vui lòng chọn giờ nhận phòng.")
    private LocalTime gioBatDau;

    @NotNull(message = "Vui lòng chọn giờ kết thúc.")
    private LocalTime gioKetThuc;

    @NotNull(message = "Số người phải lớn hơn 0.")
    @Positive(message = "Số người phải lớn hơn 0.")
    private Integer soNguoi;

    @NotBlank(message = "Vui lòng nhập số điện thoại khách hàng.")
    private String soDienThoai;

    @NotBlank(message = "Vui lòng nhập họ tên khách hàng.")
    private String hoTenKhach;

    /** RB12: TienCoc >= 0. */
    @NotNull(message = "Tiền đặt cọc không được để trống.")
    @PositiveOrZero(message = "Tiền đặt cọc không được âm.")
    private BigDecimal tienCoc;

    /** SMS | Email */
    private String xacNhanQua;

    private String ghiChu;
}
