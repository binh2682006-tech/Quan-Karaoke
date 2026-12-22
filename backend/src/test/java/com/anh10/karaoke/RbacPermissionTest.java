package com.anh10.karaoke;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RbacPermissionTest {

    @Autowired
    private MockMvc mockMvc;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    private String loginToken(String username, String portal) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"123456\",\"portal\":\"" + portal + "\"}";
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = tokenPattern.matcher(res.getResponse().getContentAsString());
        assertTrue(m.find(), "Không lấy được token");
        return m.group(1);
    }

    @Test
    void quanLyMenuKhongCoManHinhVanHanhVaSoDoPhongChiXem() throws Exception {
        String token = loginToken("quanly", "INTERNAL");
        MvcResult res = mockMvc.perform(get("/api/menu/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        String body = res.getResponse().getContentAsString();

        assertFalse(body.contains("/dat-phong"), "Quản lý không được có menu Đặt phòng");
        assertFalse(body.contains("/goi-dich-vu"), "Quản lý không được có menu Gọi dịch vụ");
        assertFalse(body.contains("/thanh-toan"), "Quản lý không được có menu Thanh toán");
        assertFalse(body.contains("/nhap-hang"), "Quản lý không được có menu Nhập hàng");

        assertTrue(body.contains("/so-do-phong"));
        assertTrue(body.contains("/quan-ly-khieu-nai"));
        assertTrue(body.contains("/quan-ly-duyet-kho"));
        assertTrue(body.contains("/quan-ly-phong"));
        assertTrue(body.contains("/quan-ly-dich-vu"));
        assertTrue(body.contains("/quan-ly-tai-khoan"));
        assertTrue(body.contains("/bao-cao"));

        // MH06 với Quản lý: quyenThaoTac = false, readOnly = true
        int mh06 = body.indexOf("\"maCN\":\"MH06\"");
        assertTrue(mh06 >= 0);
        String mh06Part = body.substring(mh06, Math.min(body.length(), mh06 + 260));
        assertTrue(mh06Part.contains("\"quyenThaoTac\":false"));
        assertTrue(mh06Part.contains("\"readOnly\":true"));

        // Quản lý chỉ có 2 nhóm: Giám sát & Phê duyệt và Quản trị hệ thống
        assertEquals(2, countOccurrences(body, "\"maNhomCN\":"));
        assertFalse(body.contains("Vận hành quán"));
        assertTrue(body.contains("Giám sát & Phê duyệt"));
        assertTrue(body.contains("Quản trị hệ thống"));
    }

    @Test
    void nhanVienMenuChiGomNhomVanHanhVaThaoTacDayDu() throws Exception {
        String token = loginToken("nhanvien", "INTERNAL");
        MvcResult res = mockMvc.perform(get("/api/menu/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        String body = res.getResponse().getContentAsString();

        assertTrue(body.contains("/so-do-phong"));
        assertTrue(body.contains("/dat-phong"));
        assertTrue(body.contains("/goi-dich-vu"));
        assertTrue(body.contains("/thanh-toan"));
        assertTrue(body.contains("/nhap-hang"));

        assertFalse(body.contains("/quan-ly-khieu-nai"));
        assertFalse(body.contains("/quan-ly-duyet-kho"));
        assertFalse(body.contains("/quan-ly-tai-khoan"));
        assertFalse(body.contains("/bao-cao"));

        int mh06 = body.indexOf("\"maCN\":\"MH06\"");
        assertTrue(mh06 >= 0);
        String mh06Part = body.substring(mh06, Math.min(body.length(), mh06 + 260));
        assertTrue(mh06Part.contains("\"quyenThaoTac\":true"));
        assertTrue(mh06Part.contains("\"readOnly\":false"));
    }

    @Test
    void khachHangGoiApiNoiBoBiChan403() throws Exception {
        String token = loginToken("0988123456", "CUSTOMER");
        mockMvc.perform(get("/api/menu/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void chuaDangNhapGoiMenuTra401() throws Exception {
        mockMvc.perform(get("/api/menu/me"))
                .andExpect(status().isUnauthorized());
    }

    private long countOccurrences(String text, String token) {
        long count = 0;
        int idx = 0;
        while ((idx = text.indexOf(token, idx)) >= 0) {
            count++;
            idx += token.length();
        }
        return count;
    }
}
