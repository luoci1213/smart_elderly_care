package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("res_check_out")
public class ResCheckOut {

    @TableId(value = "check_out_id", type = IdType.AUTO)
    private Long checkOutId;

    @TableField("check_in_id")
    private Long checkInId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("org_id")
    private Long orgId;

    @TableField("check_out_date")
    private LocalDate checkOutDate;

    @TableField("check_out_reason")
    private String checkOutReason;

    @TableField("check_out_type")
    private String checkOutType;

    @TableField("refund_amount")
    private BigDecimal refundAmount;

    @TableField("handler_id")
    private Long handlerId;

    @TableField("remark")
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
