package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("res_salary_welfare")
public class SalaryWelfare {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("staff_id")
    private Long staffId;

    @TableField("staff_name")
    private String staffName;

    @TableField("month")
    private String month;

    @TableField("base_salary")
    private BigDecimal baseSalary;

    @TableField("bonus")
    private BigDecimal bonus;

    @TableField("welfare")
    private BigDecimal welfare;

    @TableField("deduction")
    private BigDecimal deduction;

    @TableField("actual_amount")
    private BigDecimal actualAmount;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;
}
