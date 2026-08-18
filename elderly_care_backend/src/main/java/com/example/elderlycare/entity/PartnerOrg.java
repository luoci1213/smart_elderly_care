package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("res_partner_org")
public class PartnerOrg {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("org_name")
    private String orgName;

    @TableField("contact_name")
    private String contactName;

    @TableField("contact_phone")
    private String contactPhone;

    @TableField("org_type")
    private String orgType;

    @TableField("address")
    private String address;

    @TableField("cooperation_content")
    private String cooperationContent;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;
}
