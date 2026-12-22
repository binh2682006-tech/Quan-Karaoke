package com.anh10.karaoke.service;

import com.anh10.karaoke.entity.ThamSo;
import com.anh10.karaoke.repository.MasterRepositories.ThamSoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service trung tâm đọc và cập nhật các tham số động TS01–TS10 trong bảng THAMSO.
 */
@Service
public class ThamSoService {

    private final ThamSoRepository thamSoRepository;

    public ThamSoService(ThamSoRepository thamSoRepository) {
        this.thamSoRepository = thamSoRepository;
    }

    public BigDecimal getDecimal(String maTS) {
        return thamSoRepository.findById(maTS)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tham số hệ thống: " + maTS))
                .getGiaTri();
    }

    public int getInt(String maTS) {
        return getDecimal(maTS).intValue();
    }

    public List<ThamSo> getAll() {
        return thamSoRepository.findAll(Sort.by(Sort.Direction.ASC, "maTS"));
    }

    @Transactional
    public ThamSo update(String maTS, BigDecimal giaTriMoi) {
        ThamSo thamSo = thamSoRepository.findById(maTS)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tham số hệ thống: " + maTS));
        thamSo.setGiaTri(giaTriMoi);
        return thamSoRepository.save(thamSo);
    }
}
