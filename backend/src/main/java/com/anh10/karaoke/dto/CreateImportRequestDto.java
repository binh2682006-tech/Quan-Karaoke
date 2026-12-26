package com.anh10.karaoke.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateImportRequestDto {

    @NotBlank(message = "Nhà cung cấp không được để trống.")
    private String nhaCungCap;

    /** Tùy chọn: nếu để trống hệ thống tự sinh DG-YYYYMMDD-XXXX */
    private String maDonGiaoHang;

    private String nguoiGiao;

    /** Khớp | Chênh lệch */
    private String doiChieu;

    private String ghiChu;

    /** True nếu nhân viên từ chối nhận hàng ngay tại cửa kho (lưu biên bản 0đ, chưa cộng kho). */
    private Boolean tuChoiNhanTaiKho = false;

    @NotEmpty(message = "Phiếu nhập phải có ít nhất 1 mặt hàng.")
    @Valid
    private List<ItemDto> items;

    @Data
    public static class ItemDto {
        @NotBlank(message = "Mã dịch vụ không được để trống.")
        private String maDichVu;

        @NotNull(message = "Số lượng nhập không được để trống.")
        @Min(value = 1, message = "Số lượng nhập phải lớn hơn 0 (RB16).")
        private Integer soLuong;

        @NotNull(message = "Đơn giá nhập không được để trống.")
        @DecimalMin(value = "0.01", message = "Đơn giá nhập phải lớn hơn 0 (RB17).")
        private BigDecimal donGiaNhap;

        private String chenhLech;
    }
}
