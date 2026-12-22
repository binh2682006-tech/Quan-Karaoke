package com.anh10.karaoke.dto;

import java.util.List;

/**
 * Phản hồi MH04 khi kiểm tra phiên phòng hiện tại của khách.
 *
 * @param phienCuaToi  các phòng đang hát mà khách là chủ phòng (Tầng 1)
 * @param phienTheoMa  phiên khớp mã phiên phòng khách nhập (Tầng 2), null nếu không có
 */
public record ActiveSessionResponse(
        List<SessionInfoDto> phienCuaToi,
        SessionInfoDto phienTheoMa
) {
}
