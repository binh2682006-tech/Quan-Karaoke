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
 * DTO khách hàng gửi đơn gọi dịch vụ tại phòng đang hát (MH04, RB20).
 */
@Getter
@Setter
public class CustomerServiceOrderRequest {

    @NotBlank(message = "Vui lòng chọn phòng đang hát.")
    private String maPhong;

    /** Bắt buộc khi khách không phải chủ phòng đang hát. */
    private String maPhienCode;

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
