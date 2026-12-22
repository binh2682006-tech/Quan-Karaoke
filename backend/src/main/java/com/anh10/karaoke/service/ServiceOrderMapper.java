package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.ServiceOrderResponse;
import com.anh10.karaoke.entity.ChiTietGoiDichVu;
import com.anh10.karaoke.entity.PhieuGoiDichVu;
import com.anh10.karaoke.repository.ChiTietGoiDichVuRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Chuyển entity PHIEUGOIDICHVU (+ chi tiết) sang DTO dùng chung cho MH04, MH05, MH08.
 */
@Service
public class ServiceOrderMapper {

    private final ChiTietGoiDichVuRepository chiTietGoiDichVuRepository;

    public ServiceOrderMapper(ChiTietGoiDichVuRepository chiTietGoiDichVuRepository) {
        this.chiTietGoiDichVuRepository = chiTietGoiDichVuRepository;
    }

    public ServiceOrderResponse toDto(PhieuGoiDichVu p) {
        List<ChiTietGoiDichVu> chiTiets = chiTietGoiDichVuRepository
                .findByPhieuGoiDichVu_MaPhieuGoi(p.getMaPhieuGoi());
        List<ServiceOrderResponse.Item> items = new ArrayList<>();
        BigDecimal tongTien = BigDecimal.ZERO;
        for (ChiTietGoiDichVu ct : chiTiets) {
            BigDecimal donGia = ct.getDonGia() == null ? BigDecimal.ZERO : ct.getDonGia();
            BigDecimal thanhTien = ct.getThanhTien() == null
                    ? donGia.multiply(BigDecimal.valueOf(ct.getSoLuong() == null ? 0 : ct.getSoLuong()))
                    : ct.getThanhTien();
            items.add(new ServiceOrderResponse.Item(
                    ct.getDichVu() == null ? null : ct.getDichVu().getMaDichVu(),
                    ct.getDichVu() == null ? null : ct.getDichVu().getTenDichVu(),
                    ct.getSoLuong(),
                    donGia,
                    thanhTien));
            tongTien = tongTien.add(thanhTien);
        }

        String maKH = null;
        String tenKhach = null;
        if (p.getKhachHang() != null) {
            maKH = p.getKhachHang().getMaKH();
            tenKhach = p.getKhachHang().getHoTen();
        } else if (p.getPhienPhong() != null) {
            if (p.getPhienPhong().getKhachHang() != null) {
                maKH = p.getPhienPhong().getKhachHang().getMaKH();
            }
            tenKhach = p.getPhienPhong().getTenKhach();
        }

        return new ServiceOrderResponse(
                p.getMaPhieuGoi(),
                p.getKenhGoi(),
                p.getThoiGianGoi(),
                p.getTrangThai(),
                p.getPhongHat() == null ? null : p.getPhongHat().getMaPhong(),
                p.getPhienPhong() == null ? null : p.getPhienPhong().getMaPhienCode(),
                maKH,
                tenKhach,
                p.getGhiChu(),
                items,
                tongTien);
    }
}
