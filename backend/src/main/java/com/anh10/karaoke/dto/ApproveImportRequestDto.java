package com.anh10.karaoke.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApproveImportRequestDto {

    @NotNull(message = "Vui lòng chọn phê duyệt hoặc từ chối.")
    private Boolean pheDuyet;

    /** Bắt buộc không rỗng khi pheDuyet == false. */
    private String lyDoPhanHoi;
}
