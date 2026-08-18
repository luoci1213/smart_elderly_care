package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.DtySupplier;
import com.example.elderlycare.mapper.DtySupplierMapper;
import com.example.elderlycare.service.DtySupplierService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DtySupplierServiceImpl extends ServiceImpl<DtySupplierMapper, DtySupplier> implements DtySupplierService {

    @Override
    public List<Map<String, Object>> listWithIngredientCount() {
        return baseMapper.supplierListWithCount();
    }
}
