package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@TableName("res_discharge_settlement")
public class DischargeSettlement {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("elderly_name")
    private String elderlyName;

    @TableField("total_cost")
    private BigDecimal totalCost;

    @TableField("paid_amount")
    private BigDecimal paidAmount;

    @TableField("refund_amount")
    private BigDecimal refundAmount;

    @TableField("settle_date")
    private LocalDate settleDate;

    @TableField("settled_by")
    private String settledBy;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;
}
