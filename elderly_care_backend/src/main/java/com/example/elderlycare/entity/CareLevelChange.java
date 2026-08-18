package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("res_care_level_change")
public class CareLevelChange {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("elderly_name")
    private String elderlyName;

    @TableField("old_level")
    private String oldLevel;

    @TableField("new_level")
    private String newLevel;

    @TableField("change_reason")
    private String changeReason;

    @TableField("apply_date")
    private LocalDate applyDate;

    @TableField("status")
    private String status;

    @TableField("reviewer")
    private String reviewer;

    @TableField("review_time")
    private LocalDateTime reviewTime;

    @TableField("remark")
    private String remark;
}
