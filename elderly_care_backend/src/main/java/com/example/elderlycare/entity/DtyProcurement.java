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
@TableName("dty_procurement")
public class DtyProcurement {

    @TableId(value = "procurement_id", type = IdType.AUTO)
    private Long procurementId;

    @TableField("procurement_no")
    private String procurementNo;

    @TableField("supplier_id")
    private Long supplierId;

    @TableField("ingredient_id")
    private Long ingredientId;

    @TableField("quantity")
    private BigDecimal quantity;

    @TableField("unit_price")
    private BigDecimal unitPrice;

    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField("order_date")
    private LocalDate orderDate;

    @TableField("expected_date")
    private LocalDate expectedDate;

    @TableField("actual_date")
    private LocalDate actualDate;

    @TableField("status")
    private String status;

    @TableField("applicant_id")
    private Long applicantId;

    @TableField("receiver_id")
    private Long receiverId;

    @TableField("org_id")
    private Long orgId;

    @TableField("remark")
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
