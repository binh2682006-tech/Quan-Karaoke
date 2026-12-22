package com.anh10.karaoke.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO Nhân viên lập phiếu gọi dịch vụ trực tiếp cho phòng đang hát (MH08).
 */
@Getter
@Setter
public class StaffServiceOrderRequest {

    @NotBlank(message = "Vui lòng chọn phòng đang hát.")
    private String maPhong;

    @NotEmpty(message = "Giỏ dịch vụ đang trống.")
    private List<@Valid Item> items;

    @Getter
    @Setter
    public static class Item {

        @NotBlank(message = "Thiếu mã dịch vụ.")
        private String maDichVu;

        @NotNull(message = "Số lượng phải lớn hơn 0.")
        @Positive(message = "Số lượng phải lớn hơn 0.")
        private Integer soLuong;
    }
}
