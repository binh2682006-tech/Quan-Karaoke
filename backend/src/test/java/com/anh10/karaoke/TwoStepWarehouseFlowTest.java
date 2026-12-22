package com.anh10.karaoke;

import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TwoStepWarehouseFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DichVuRepository dichVuRepository;

    private String login(String user, String pass) throws Exception {
        String body = "{\"username\":\"" + user + "\",\"password\":\"" + pass + "\",\"portal\":\"INTERNAL\"}";
        MvcResult r = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn();
        Matcher m = Pattern.compile("\"token\":\"([^\"]+)\"").matcher(r.getResponse().getContentAsString());
        m.find();
        return m.group(1);
    }

    @Test
    void nhanVienLapYeuCauChuaCongTonVaChanQuyenCheo() throws Exception {
        String nvToken = login("nhanvien", "123456");
        String qlToken = login("quanly", "123456");

        int tonTruoc = dichVuRepository.findById("DV01").orElseThrow().getSoLuongTon();

        String payload = """
                {
                  "nhaCungCap": "NCC Test",
                  "maDonGiaoHang": "DG-TEST-01",
                  "items": [{"maDichVu": "DV01", "soLuong": 20, "donGiaNhap": 6000}]
                }
                """;

        // Quản lý KHÔNG được lập phiếu nhập hàng (403)
        mockMvc.perform(post("/api/nhan-vien/nhap-hang/yeu-cau")
                        .header("Authorization", "Bearer " + qlToken)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isForbidden());

        // Nhân viên lập phiếu -> Chờ duyệt, tồn kho CHƯA tăng
        mockMvc.perform(post("/api/nhan-vien/nhap-hang/yeu-cau")
                        .header("Authorization", "Bearer " + nvToken)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Chờ duyệt"));

        assertEquals(tonTruoc, dichVuRepository.findById("DV01").orElseThrow().getSoLuongTon());

        // Nhân viên KHÔNG được tự phê duyệt phiếu (403)
        mockMvc.perform(patch("/api/quan-ly/nhap-hang/NH-0016/quyet-dinh")
                        .header("Authorization", "Bearer " + nvToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pheDuyet\":true}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void quanLyTuChoiThieuLyDoBiChan_VaPheDuyetNH0016CongKho48() throws Exception {
        String qlToken = login("quanly", "123456");

        // Từ chối không nhập lý do -> 400
        mockMvc.perform(patch("/api/quan-ly/nhap-hang/NH-0016/quyet-dinh")
                        .header("Authorization", "Bearer " + qlToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pheDuyet\":false,\"lyDoPhanHoi\":\"\"}"))
                .andExpect(status().isBadRequest());

        // Phê duyệt NH-0016 (DV09 Coca-Cola: 0 -> 48)
        int cocaTruoc = dichVuRepository.findById("DV09").orElseThrow().getSoLuongTon();
        mockMvc.perform(patch("/api/quan-ly/nhap-hang/NH-0016/quyet-dinh")
                        .header("Authorization", "Bearer " + qlToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pheDuyet\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đã nhập kho"));

        assertEquals(cocaTruoc + 48, dichVuRepository.findById("DV09").orElseThrow().getSoLuongTon());

        // Duyệt lại lần 2 -> 400
        mockMvc.perform(patch("/api/quan-ly/nhap-hang/NH-0016/quyet-dinh")
                        .header("Authorization", "Bearer " + qlToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pheDuyet\":true}"))
                .andExpect(status().isBadRequest());

        // Xem tổng quan Quản lý
        mockMvc.perform(get("/api/quan-ly/nhap-hang")
                        .header("Authorization", "Bearer " + qlToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phieuDaDuyetCount").isNumber());
    }
}
