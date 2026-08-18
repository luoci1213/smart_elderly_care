package com.example.elderlycare.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.elderlycare.entity.DtySupplier;

import java.util.List;
import java.util.Map;

public interface DtySupplierService extends IService<DtySupplier> {
    List<Map<String, Object>> listWithIngredientCount();
}
