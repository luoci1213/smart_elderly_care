package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("res_admission_fee")
public class AdmissionFee {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("elderly_name")
    private String elderlyName;

    @TableField("gender")
    private String gender;

    @TableField("age")
    private Integer age;

    @TableField("bed_no")
    private String bedNo;

    @TableField("check_in_date")
    private String checkInDate;

    @TableField("days")
    private Integer days;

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

    @TableField("anding_deduction")
    private BigDecimal andingDeduction;

    @TableField("id_card")
    private String idCard;

    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField("settled_by")
    private String settledBy;

    @TableField("status")
    private String status; // PENDING 待核定 / SETTLED 已核定

    @TableField("remark")
    private String remark;

    @TableField("settled_at")
    private LocalDateTime settledAt;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
