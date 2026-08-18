package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("fac_care_level")
public class FacCareLevel {

    @TableId(value = "level_id", type = IdType.AUTO)
    private Long levelId;

    @TableField("level_name")
    private String levelName;

    @TableField("level_code")
    private String levelCode;

    @TableField("daily_fee")
    private BigDecimal dailyFee;

    @TableField("monthly_fee")
    private BigDecimal monthlyFee;

    @TableField("description")
    private String description;

    @TableField("org_id")
    private Long orgId;

    @TableField("status")
    private Integer status;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
