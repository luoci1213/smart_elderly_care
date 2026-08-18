package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.DtyProcurement;
import com.example.elderlycare.mapper.DtyProcurementMapper;
import com.example.elderlycare.service.DtyProcurementService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DtyProcurementServiceImpl extends ServiceImpl<DtyProcurementMapper, DtyProcurement> implements DtyProcurementService {

    @Override
    public Page<Map<String, Object>> purchasePage(Page<Map<String, Object>> page, Long orgId, String expectedDate, String status) {
        // 先查全部（已按 created_at DESC 排序）
        Page<Map<String, Object>> result = baseMapper.purchasePage(page);
        List<Map<String, Object>> records = result.getRecords();

        // Java 层过滤
        if (orgId != null) {
            records = records.stream()
                .filter(r -> orgId.equals(r.get("orgId")))
                .collect(Collectors.toList());
        }
        if (expectedDate != null && !expectedDate.isEmpty()) {
            records = records.stream()
                .filter(r -> expectedDate.equals(r.get("expectedDate")))
                .collect(Collectors.toList());
        }
        if (status != null && !status.isEmpty()) {
            records = records.stream()
                .filter(r -> status.equals(r.get("status")))
                .collect(Collectors.toList());
        }

        result.setRecords(records);
        result.setTotal(records.size());
        return result;
    }

    @Override
    public Map<String, Object> getPurchaseDetail(Long id) {
        return baseMapper.getPurchaseDetail(id);
    }
}
