package com.anh10.karaoke.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO Nhân viên (MH09) gửi yêu cầu khiếu nại / điều chỉnh hóa đơn lên Quản lý.
 */
@Getter
@Setter
public class CreateComplaintRequest {

    @NotBlank(message = "Vui lòng chọn phòng đang hát.")
    private String maPhong;

    @NotBlank(message = "Vui lòng nhập nội dung khách hàng phản ánh.")
    private String noiDung;

    /** Định dạng HH:mm, tùy chọn. */
    private String deXuatGioRa;

    @Valid
    private List<Item> deXuatItems;

    @Getter
    @Setter
    public static class Item {

        @NotNull(message = "Thiếu mã dòng phiếu gọi dịch vụ.")
        private Integer maChiTietGoi;

        @NotNull(message = "Số lượng đề xuất không được trống.")
        @Min(value = 0, message = "Số lượng đề xuất phải >= 0.")
        private Integer slDeXuat;
    }
}
