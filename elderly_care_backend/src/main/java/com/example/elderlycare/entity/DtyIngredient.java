package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("dty_ingredient")
public class DtyIngredient {

    @TableId(value = "ingredient_id", type = IdType.AUTO)
    private Long ingredientId;

    @TableField("ingredient_name")
    private String ingredientName;

    @TableField("category")
    private String category;

    @TableField("unit")
    private String unit;

    @TableField("unit_price")
    private BigDecimal unitPrice;

    @TableField("default_supplier_id")
    private Long defaultSupplierId;

    @TableField("storage_condition")
    private String storageCondition;

    @TableField("shelf_life_days")
    private Integer shelfLifeDays;

    @TableField("org_id")
    private Long orgId;

    @TableField("status")
    private Integer status;

    @TableField("created_at")
    private LocalDateTime createdAt;

    // 价格字段
    @TableField("wholesale_price")
    private BigDecimal wholesalePrice;

    @TableField("retail_price")
    private BigDecimal retailPrice;

    @TableField("purchase_price")
    private BigDecimal purchasePrice;

    @TableField("price_updated_at")
    private LocalDateTime priceUpdatedAt;
}
