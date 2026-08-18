package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("sys_organization")
public class SysOrganization {

    @TableId(value = "org_id", type = IdType.AUTO)
    private Long orgId;

    @TableField("org_name")
    private String orgName;

    @TableField("org_code")
    private String orgCode;

    @TableField("org_type")
    private String orgType;

    @TableField("org_level")
    private String orgLevel;

    @TableField("parent_org_id")
    private Long parentOrgId;

    @TableField("contact_person")
    private String contactPerson;

    @TableField("contact_phone")
    private String contactPhone;

    @TableField("address")
    private String address;

    @TableField("province")
    private String province;

    @TableField("city")
    private String city;

    @TableField("district")
    private String district;

    @TableField("bed_capacity")
    private Integer bedCapacity;

    @TableField("occupied_beds")
    private Integer occupiedBeds;

    @TableField("service_scope")
    private String serviceScope;

    @TableField("license_no")
    private String licenseNo;

    @TableField("tenant_package")
    private String tenantPackage;

    @TableField("admin_account")
    private String adminAccount;

    @TableField("admin_password")
    private String adminPassword;

    @TableField("service_phone")
    private String servicePhone;

    @TableField("opening_date")
    private LocalDate openingDate;

    @TableField("legal_representative")
    private String legalRepresentative;

    @TableField("legal_rep_phone")
    private String legalRepPhone;

    @TableField("credit_code")
    private String creditCode;

    @TableField("health_license")
    private Integer healthLicense;

    @TableField("medical_qualification")
    private Integer medicalQualification;

    @TableField("property_type")
    private String propertyType;

    @TableField("business_license")
    private String businessLicense;

    @TableField("org_images")
    private String orgImages;

    @TableField("status")
    private Integer status;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
