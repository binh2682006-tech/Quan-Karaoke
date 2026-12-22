package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.CustomerServiceOrderRequest;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service dùng chung thực thi UC KiemTraTonKho (RB10, RB11):
 * chỉ cho gọi món đang bán và số lượng không vượt quá tồn kho hiện tại.
 */
@Service
public class TonKhoValidatorService {

    public static final String TRANG_THAI_DANG_BAN = "Đang bán";

    private final DichVuRepository dichVuRepository;

    public TonKhoValidatorService(DichVuRepository dichVuRepository) {
        this.dichVuRepository = dichVuRepository;
    }

    /** Trả về danh sách lỗi chi tiết từng món thiếu tồn / ngừng bán; rỗng nếu hợp lệ. */
    @Transactional(readOnly = true)
    public List<String> kiemTraTonKho(List<CustomerServiceOrderRequest.Item> items) {
        List<String> loi = new ArrayList<>();
        if (items == null || items.isEmpty()) {
            loi.add("Giỏ dịch vụ đang trống.");
            return loi;
        }

        Map<String, Integer> gopTheoMa = new LinkedHashMap<>();
        for (CustomerServiceOrderRequest.Item item : items) {
            if (item == null || item.getMaDichVu() == null || item.getMaDichVu().isBlank()) {
                loi.add("Thiếu mã dịch vụ trong giỏ.");
                continue;
            }
            if (item.getSoLuong() == null || item.getSoLuong() <= 0) {
                loi.add("Số lượng món " + item.getMaDichVu() + " phải lớn hơn 0.");
                continue;
            }
            String ma = item.getMaDichVu().trim();
            gopTheoMa.merge(ma, item.getSoLuong(), Integer::sum);
        }

        for (Map.Entry<String, Integer> entry : gopTheoMa.entrySet()) {
            String maDichVu = entry.getKey();
            int soLuong = entry.getValue();
            DichVu dv = dichVuRepository.findById(maDichVu).orElse(null);
            if (dv == null) {
                loi.add("Dịch vụ " + maDichVu + " không tồn tại.");
                continue;
            }
            if (!TRANG_THAI_DANG_BAN.equals(dv.getTrangThai())) {
                loi.add("Món " + dv.getTenDichVu() + " đã ngừng bán.");
                continue;
            }
            int ton = dv.getSoLuongTon() == null ? 0 : dv.getSoLuongTon();
            if (soLuong > ton) {
                loi.add("Món " + dv.getTenDichVu() + " chỉ còn " + ton
                        + " phần, không đủ cho " + soLuong + " phần.");
            }
        }
        return loi;
    }

    /** Kiểm tra tồn kho, ném 400 kèm chi tiết nếu có món không hợp lệ; trả danh sách món đã gộp. */
    @Transactional(readOnly = true)
    public List<MonHopLe> xacThucTonKho(List<CustomerServiceOrderRequest.Item> items) {
        List<String> loi = kiemTraTonKho(items);
        if (!loi.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, String.join(" ", loi));
        }
        Map<String, Integer> gopTheoMa = new LinkedHashMap<>();
        for (CustomerServiceOrderRequest.Item item : items) {
            gopTheoMa.merge(item.getMaDichVu().trim(), item.getSoLuong(), Integer::sum);
        }
        List<MonHopLe> ketQua = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : gopTheoMa.entrySet()) {
            DichVu dv = dichVuRepository.findById(entry.getKey()).orElseThrow();
            ketQua.add(new MonHopLe(dv, entry.getValue()));
        }
        return ketQua;
    }

    public record MonHopLe(DichVu dichVu, int soLuong) {
    }
}
