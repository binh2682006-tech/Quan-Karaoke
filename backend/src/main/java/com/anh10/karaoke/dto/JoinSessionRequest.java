package com.anh10.karaoke.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO bạn đi cùng nhập mã phiên phòng để mở khóa gọi dịch vụ (MH04 - RB20).
 */
@Getter
@Setter
public class JoinSessionRequest {

    @NotBlank(message = "Vui lòng nhập mã phiên phòng.")
    private String maPhienCode;
}
