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
@TableName("fin_transaction")
public class FinTransaction {

    @TableId(value = "transaction_id", type = IdType.AUTO)
    private Long transactionId;

    @TableField("transaction_no")
    private String transactionNo;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("transaction_type")
    private String transactionType;

    @TableField("fee_type")
    private String feeType;

    @TableField("amount")
    private BigDecimal amount;

    @TableField("payment_method")
    private String paymentMethod;

    @TableField("transaction_date")
    private LocalDate transactionDate;

    @TableField("related_type")
    private String relatedType;

    @TableField("related_id")
    private Long relatedId;

    @TableField("payer_name")
    private String payerName;

    @TableField("handler_id")
    private Long handlerId;

    @TableField("org_id")
    private Long orgId;

    @TableField("remark")
    private String remark;

    @TableField("status")
    private String status;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
