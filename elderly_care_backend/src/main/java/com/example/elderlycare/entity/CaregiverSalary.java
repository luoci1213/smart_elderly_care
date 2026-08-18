package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("res_caregiver_salary")
public class CaregiverSalary {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("caregiver_id")
    private Long caregiverId;

    @TableField("caregiver_name")
    private String caregiverName;

    @TableField("month")
    private String month;

    @TableField("base_salary")
    private BigDecimal baseSalary;

    @TableField("performance")
    private BigDecimal performance;

    @TableField("bonus")
    private BigDecimal bonus;

    @TableField("deduction")
    private BigDecimal deduction;

    @TableField("actual_amount")
    private BigDecimal actualAmount;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;
}
