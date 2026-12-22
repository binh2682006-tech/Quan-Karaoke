package com.anh10.karaoke.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO yêu cầu tính thử hóa đơn tạm tính tại MH09 (Phần 14).
 * Các trường gioVao / gioRa / maKhungGio / maUuDai để trống sẽ lấy mặc định theo phiên phòng.
 */
@Getter
@Setter
public class BillPreviewRequest {

    @NotBlank(message = "Vui lòng chọn phòng đang hát cần thanh toán.")
    private String maPhong;

    /** Định dạng HH:mm. */
    private String gioVao;

    /** Định dạng HH:mm (hỗ trợ ca qua 00:00 đêm). */
    private String gioRa;

    /** Mặc định GIO_THUONG nếu để trống. */
    private String maKhungGio;

    /** Mặc định KM00 nếu để trống. */
    private String maUuDai;
}
