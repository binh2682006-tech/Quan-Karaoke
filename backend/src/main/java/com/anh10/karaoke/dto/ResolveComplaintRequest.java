package com.anh10.karaoke.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO Quản lý (MH10) thẩm định và ra quyết định đối với phiếu khiếu nại.
 */
@Getter
@Setter
public class ResolveComplaintRequest {

    @NotNull(message = "Vui lòng chọn Chấp nhận hoặc Từ chối.")
    private Boolean chapNhan;

    /** Định dạng HH:mm, tùy chọn. */
    private String gioRaDuyet;

    @Valid
    private List<Item> duyetItems;

    @NotBlank(message = "Vui lòng nhập ý kiến / căn cứ xử lý của Quản lý.")
    private String phanHoiQuanLy;

    @Getter
    @Setter
    public static class Item {

        @NotNull(message = "Thiếu mã chi tiết khiếu nại.")
        private Integer maCTKN;

        @NotNull(message = "Số lượng duyệt không được trống.")
        @Min(value = 0, message = "Số lượng duyệt phải >= 0.")
        private Integer slDuyet;
    }
}
