package com.example.elderlycare.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.elderlycare.entity.DtyProcurement;

import java.util.Map;

public interface DtyProcurementService extends IService<DtyProcurement> {
    Page<Map<String, Object>> purchasePage(Page<Map<String, Object>> page, Long orgId, String expectedDate, String status);
    Map<String, Object> getPurchaseDetail(Long id);
}
