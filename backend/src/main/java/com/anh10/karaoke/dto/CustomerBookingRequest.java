package com.anh10.karaoke.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO khách hàng gửi yêu cầu đặt phòng trực tuyến (MH03).
 */
@Getter
@Setter
public class CustomerBookingRequest {

    @NotBlank(message = "Vui lòng chọn phòng.")
    private String maPhong;

    @NotNull(message = "Số người phải lớn hơn 0.")
    @Positive(message = "Số người phải lớn hơn 0.")
    private Integer soNguoi;

    @NotNull(message = "Vui lòng chọn ngày hát.")
    private LocalDate ngayHat;

    @NotNull(message = "Vui lòng chọn giờ nhận phòng.")
    private LocalTime gioBatDau;

    @NotNull(message = "Vui lòng chọn giờ kết thúc.")
    private LocalTime gioKetThuc;

    /** SMS | Email */
    private String xacNhanQua;

    private String ghiChu;
}
