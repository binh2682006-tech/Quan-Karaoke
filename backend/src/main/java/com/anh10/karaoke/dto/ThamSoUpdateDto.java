package com.anh10.karaoke.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ThamSoUpdateDto {

    @NotBlank(message = "Mã tham số không được để trống.")
    private String maTS;

    @NotNull(message = "Giá trị tham số không được để trống.")
    @DecimalMin(value = "0.01", message = "Giá trị tham số phải lớn hơn 0.")
    private BigDecimal giaTri;

    private String ghiChu;
}
