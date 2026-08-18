package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Data;

@Data
@TableName("med_ward_round")
public class MedWardRound {

    @TableId(value = "round_id", type = IdType.AUTO)
    private Long roundId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("bed_id")
    private Long bedId;

    @TableField("round_date")
    private LocalDate roundDate;

    @TableField("round_time")
    private LocalTime roundTime;

    @TableField("round_type")
    private String roundType;

    @TableField("general_condition")
    private String generalCondition;

    @TableField("complaint")
    private String complaint;

    @TableField("advice")
    private String advice;

    @TableField("doctor_id")
    private Long doctorId;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
