package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@TableName("res_admission")
public class ResAdmission {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("elderly_name")
    private String elderlyName;

    @TableField("id_card")
    private String idCard;

    @TableField("gender")
    private String gender;

    @TableField("bed_id")
    private Long bedId;

    @TableField("bed_no")
    private String bedNo;

    @TableField("applicant_name")
    private String applicantName;

    @TableField("applicant_time")
    private LocalDateTime applicantTime;

    @TableField("status")
    private String status;

    @TableField("check_in_date")
    private LocalDate checkInDate;

    @TableField("duration_months")
    private Integer durationMonths;

    @TableField("care_level")
    private String careLevel;

    @TableField("booker_name")
    private String bookerName;

    @TableField("booker_phone")
    private String bookerPhone;

    @TableField("relationship")
    private String relationship;

    @TableField("bed_fee")
    private BigDecimal bedFee;

    @TableField("care_fee")
    private BigDecimal careFee;

    @TableField("meal_fee")
    private BigDecimal mealFee;

    @TableField("deposit")
    private BigDecimal deposit;

    @TableField("one_time_fee")
    private BigDecimal oneTimeFee;

    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField("remark")
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    // 非持久化字段
    @TableField(exist = false)
    private String avatar;

    @TableField(exist = false)
    private List<Map<String, Object>> familyMembers;
}
