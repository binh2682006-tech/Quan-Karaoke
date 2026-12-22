package com.anh10.karaoke.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

/** DTO cho PATCH /api/so-do-phong/{maPhong}/trang-thai. */
@Getter
@Setter
public class UpdateRoomStatusRequest {

    /** Trống | Đang hát | Đang dọn | Bảo trì */
    @NotBlank(message = "Vui lòng chọn trạng thái mới.")
    private String trangThaiMoi;

    /** Mã phiếu đặt trước đang Đã xác nhận của phòng (nếu nhận khách từ lịch đặt). */
    private String maPhieuDat;

    /** Bắt buộc khi chuyển sang Đang hát và không có phiếu đặt. */
    private String tenKhach;

    /** Bắt buộc khi chuyển sang Đang hát (nếu không có phiếu đặt thì lấy theo phiếu). */
    private LocalTime gioVao;
}
