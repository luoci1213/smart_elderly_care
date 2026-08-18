package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("mkt_lead")
public class MktLead {

    @TableId(value = "lead_id", type = IdType.AUTO)
    private Long leadId;

    @TableField("elderly_name")
    private String elderlyName;

    @TableField("gender")
    private String gender;

    @TableField("age")
    private Integer age;

    @TableField("phone")
    private String phone;

    @TableField("family_contact")
    private String familyContact;

    @TableField("family_phone")
    private String familyPhone;

    @TableField("source_channel")
    private String sourceChannel;

    @TableField("interest_level")
    private String interestLevel;

    @TableField("expected_date")
    private LocalDate expectedDate;

    @TableField("preferred_care_level")
    private String preferredCareLevel;

    @TableField("sales_staff_id")
    private Long salesStaffId;

    @TableField("last_follow_up")
    private LocalDateTime lastFollowUp;

    @TableField("follow_up_note")
    private String followUpNote;

    @TableField("status")
    private String status;

    @TableField("org_id")
    private Long orgId;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
