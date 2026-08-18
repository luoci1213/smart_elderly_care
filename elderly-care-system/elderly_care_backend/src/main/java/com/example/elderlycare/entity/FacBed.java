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
@TableName("fac_bed")
public class FacBed {

    @TableId(value = "bed_id", type = IdType.AUTO)
    private Long bedId;

    @TableField("bed_no")
    private String bedNo;

    @TableField("room_no")
    private String roomNo;

    @TableField("floor_no")
    private String floorNo;

    @TableField("building_name")
    private String buildingName;

    @TableField("bed_type")
    private String bedType;

    @TableField("org_id")
    private Long orgId;

    @TableField("branch_id")
    private Long branchId;

    @TableField("daily_rate")
    private BigDecimal dailyRate;

    @TableField("monthly_rate")
    private BigDecimal monthlyRate;

    @TableField("status")
    private String status;

    @TableField("current_elderly_id")
    private Long currentElderlyId;

    @TableField("check_in_date")
    private LocalDate checkInDate;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
