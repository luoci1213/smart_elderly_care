package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("hr_salary")
public class HrSalary {

    @TableId(value = "salary_id", type = IdType.AUTO)
    private Long salaryId;

    @TableField("user_id")
    private Long userId;

    @TableField("salary_month")
    private String salaryMonth;

    @TableField("base_salary")
    private BigDecimal baseSalary;

    @TableField("performance_bonus")
    private BigDecimal performanceBonus;

    @TableField("overtime_pay")
    private BigDecimal overtimePay;

    @TableField("allowance")
    private BigDecimal allowance;

    @TableField("deduction")
    private BigDecimal deduction;

    @TableField("social_insurance")
    private BigDecimal socialInsurance;

    @TableField("tax")
    private BigDecimal tax;

    @TableField("net_salary")
    private BigDecimal netSalary;

    @TableField("org_id")
    private Long orgId;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
