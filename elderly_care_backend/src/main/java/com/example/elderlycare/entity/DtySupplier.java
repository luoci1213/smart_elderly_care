package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("dty_supplier")
public class DtySupplier {

    @TableId(value = "supplier_id", type = IdType.AUTO)
    private Long supplierId;

    @TableField("supplier_name")
    private String supplierName;

    @TableField("supplier_type")
    private String supplierType;

    @TableField("contact_person")
    private String contactPerson;

    @TableField("contact_phone")
    private String contactPhone;

    @TableField("address")
    private String address;

    @TableField("business_license")
    private String businessLicense;

    @TableField("cooperation_start")
    private LocalDate cooperationStart;

    @TableField("rating")
    private Integer rating;

    @TableField("status")
    private Integer status;

    @TableField("org_id")
    private Long orgId;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
