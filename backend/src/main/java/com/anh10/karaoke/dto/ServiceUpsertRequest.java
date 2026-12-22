package com.anh10.karaoke.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ServiceUpsertRequest {

    @NotBlank(message = "Tên dịch vụ không được để trống.")
    private String tenDichVu;

    @NotBlank(message = "Nhóm dịch vụ không được để trống.")
    private String maNhomDV;

    @NotNull(message = "Đơn giá bán không được để trống.")
    @DecimalMin(value = "0.01", message = "Đơn giá bán phải lớn hơn 0 (RB08).")
    private BigDecimal donGiaBan;

    @NotNull(message = "Số lượng tồn không được để trống.")
    @Min(value = 0, message = "Số lượng tồn kho không được âm (RB09).")
    private Integer soLuongTon;

    private String trangThai;
}
