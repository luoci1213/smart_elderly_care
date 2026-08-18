package com.example.elderlycare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.elderlycare.entity.DtyProcurement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface DtyProcurementMapper extends BaseMapper<DtyProcurement> {

    @Select("SELECT p.procurement_id AS purchaseId, p.procurement_no AS purchaseCode, " +
            "p.org_id AS orgId, o.org_name AS orgName, " +
            "p.applicant_id AS applicantId, u.real_name AS applicantName, " +
            "p.expected_date AS expectedDate, p.status, " +
            "p.created_at AS createTime, p.remark, " +
            "(SELECT COUNT(*) FROM dty_procurement_item WHERE procurement_id = p.procurement_id) AS itemCount " +
            "FROM dty_procurement p " +
            "LEFT JOIN sys_organization o ON o.org_id = p.org_id " +
            "LEFT JOIN sys_user u ON u.user_id = p.applicant_id " +
            "ORDER BY p.created_at DESC")
    Page<Map<String, Object>> purchasePage(Page<Map<String, Object>> page);

    @Select("SELECT p.*, " +
            "o.org_name AS orgName, u.real_name AS applicantName, " +
            "(SELECT COUNT(*) FROM dty_procurement_item WHERE procurement_id = p.procurement_id) AS itemCount " +
            "FROM dty_procurement p " +
            "LEFT JOIN sys_organization o ON o.org_id = p.org_id " +
            "LEFT JOIN sys_user u ON u.user_id = p.applicant_id " +
            "WHERE p.procurement_id = #{id}")
    Map<String, Object> getPurchaseDetail(@Param("id") Long id);
}
