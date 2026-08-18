package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("res_debt_collection")
public class DebtCollection {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("elderly_name")
    private String elderlyName;

    @TableField("booker_name")
    private String bookerName;

    @TableField("phone")
    private String phone;

    @TableField("arrears_amount")
    private BigDecimal arrearsAmount;

    @TableField("overdue_days")
    private Integer overdueDays;

    @TableField("collector")
    private String collector;

    @TableField("collect_method")
    private String collectMethod;

    @TableField("status")
    private String status;

    @TableField("last_collect_time")
    private LocalDateTime lastCollectTime;

    @TableField("remark")
    private String remark;
}
