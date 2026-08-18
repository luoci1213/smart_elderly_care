package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("elder_care_plan")
public class ElderCarePlan {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 老人ID */
    @TableField("elderly_id")
    private Long elderlyId;

    /** 计划类型: daily / weekly / monthly */
    @TableField("plan_type")
    private String planType;

    /** 任务名称 */
    @TableField("task_name")
    private String taskName;

    /** 开始时间 HH:mm */
    @TableField("start_time")
    private String startTime;

    /** 结束时间 HH:mm */
    @TableField("end_time")
    private String endTime;

    /** 备注 */
    @TableField("remark")
    private String remark;
}
