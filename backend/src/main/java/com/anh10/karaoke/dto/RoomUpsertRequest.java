package com.anh10.karaoke.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RoomUpsertRequest {

    @NotBlank(message = "Mã phòng không được để trống.")
    private String maPhong;

    @NotBlank(message = "Tên phòng không được để trống.")
    private String tenPhong;

    @NotBlank(message = "Loại phòng không được để trống.")
    private String maLoaiPhong;

    @NotNull(message = "Sức chứa không được để trống.")
    @Min(value = 1, message = "Sức chứa phòng phải lớn hơn 0 (RB03).")
    private Integer sucChua;

    @NotNull(message = "Giá thuê theo giờ không được để trống.")
    @DecimalMin(value = "0.01", message = "Giá thuê theo giờ phải lớn hơn 0 (RB04).")
    private BigDecimal giaTheoGio;

    private String trangThai;
}
