package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("elder_schedule")
public class ElderSchedule {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 老人ID */
    @TableField("elderly_id")
    private Long elderlyId;

    /** 班次：白班 / 夜班 */
    @TableField("shift_name")
    private String shiftName;

    /** 星期：周一~周日 */
    @TableField("week_day")
    private String weekDay;

    /** 护工ID */
    @TableField("caregiver_id")
    private Long caregiverId;

    /** 护工姓名 */
    @TableField("caregiver_name")
    private String caregiverName;
}
