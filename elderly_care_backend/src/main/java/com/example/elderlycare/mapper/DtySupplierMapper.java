package com.example.elderlycare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.elderlycare.entity.DtySupplier;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DtySupplierMapper extends BaseMapper<DtySupplier> {

    @Select("SELECT s.supplier_id AS supplierId, s.supplier_name AS supplierName, " +
            "s.contact_person AS contactPerson, s.contact_phone AS contactPhone, " +
            "(SELECT COUNT(*) FROM dty_ingredient WHERE default_supplier_id = s.supplier_id) AS ingredientCount " +
            "FROM dty_supplier s " +
            "ORDER BY s.supplier_id DESC")
    List<Map<String, Object>> supplierListWithCount();
}
