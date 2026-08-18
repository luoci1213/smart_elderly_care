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
@TableName("res_check_in")
public class ResCheckIn {

    @TableId(value = "check_in_id", type = IdType.AUTO)
    private Long checkInId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("org_id")
    private Long orgId;

    @TableField("branch_id")
    private Long branchId;

    @TableField("bed_id")
    private Long bedId;

    @TableField("care_level_id")
    private Long careLevelId;

    @TableField("check_in_date")
    private LocalDate checkInDate;

    @TableField("check_in_type")
    private String checkInType;

    @TableField("source_channel")
    private String sourceChannel;

    @TableField("deposit_amount")
    private BigDecimal depositAmount;

    @TableField("contract_url")
    private String contractUrl;

    @TableField("handler_id")
    private Long handlerId;

    @TableField("remark")
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
