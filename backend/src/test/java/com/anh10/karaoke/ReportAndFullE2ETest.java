package com.anh10.karaoke;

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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReportAndFullE2ETest {

    @Autowired
    private MockMvc mockMvc;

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
    void baoCao3CheDoVaXuatExcelPdfCsv() throws Exception {
        String qlToken = login("quanly", "123456");
        String nvToken = login("nhanvien", "123456");

        // Nhân viên không có quyền xem báo cáo
        mockMvc.perform(get("/api/quan-ly/bao-cao").header("Authorization", "Bearer " + nvToken))
                .andExpect(status().isForbidden());

        // denNgay < tuNgay -> 400
        mockMvc.perform(get("/api/quan-ly/bao-cao")
                        .header("Authorization", "Bearer " + qlToken)
                        .param("tuNgay", "2026-12-20")
                        .param("denNgay", "2026-12-01"))
                .andExpect(status().isBadRequest());

        // Khoảng ngày không có dữ liệu -> coDuLieu = false
        mockMvc.perform(get("/api/quan-ly/bao-cao")
                        .header("Authorization", "Bearer " + qlToken)
                        .param("loai", "REVENUE")
                        .param("tuNgay", "2020-01-01")
                        .param("denNgay", "2020-01-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coDuLieu").value(false));

        // 3 chế độ báo cáo
        for (String loai : new String[]{"REVENUE", "SERVICES", "INVENTORY"}) {
            mockMvc.perform(get("/api/quan-ly/bao-cao")
                            .header("Authorization", "Bearer " + qlToken)
                            .param("loai", loai))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.coDuLieu").value(true));
        }

        // Xuất Excel, PDF, CSV
        for (String fmt : new String[]{"xlsx", "pdf", "csv"}) {
            MvcResult r = mockMvc.perform(get("/api/quan-ly/bao-cao/export")
                            .header("Authorization", "Bearer " + qlToken)
                            .param("loai", "REVENUE")
                            .param("format", fmt))
                    .andExpect(status().isOk())
                    .andReturn();
            assertTrue(r.getResponse().getContentAsByteArray().length > 0, "File " + fmt + " rỗng!");
        }
    }
}
