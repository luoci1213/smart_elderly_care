package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Data;

@Data
@TableName("nrs_night_patrol")
public class NrsNightPatrol {

    @TableId(value = "patrol_id", type = IdType.AUTO)
    private Long patrolId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("bed_id")
    private Long bedId;

    @TableField("patrol_date")
    private LocalDate patrolDate;

    @TableField("patrol_time")
    private LocalTime patrolTime;

    @TableField("sleep_quality")
    private String sleepQuality;

    @TableField("has_abnormal")
    private Integer hasAbnormal;

    @TableField("abnormal_detail")
    private String abnormalDetail;

    @TableField("body_temp")
    private BigDecimal bodyTemp;

    @TableField("patrol_by")
    private Long patrolBy;

    @TableField("remark")
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
