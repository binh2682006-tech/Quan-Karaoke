package com.anh10.karaoke.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO Nhân viên chốt thu tiền & lập hóa đơn tại MH09 (Phần 16).
 */
@Getter
@Setter
public class CheckoutConfirmRequest {

    @NotBlank(message = "Vui lòng chọn phòng đang hát cần thanh toán.")
    private String maPhong;

    private String gioVao;

    private String gioRa;

    private String maKhungGio;

    private String maUuDai;

    @NotBlank(message = "Vui lòng chọn phương thức thanh toán.")
    private String phuongThuc;

    private String maGiaoDich;
}
