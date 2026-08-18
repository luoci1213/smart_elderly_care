package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("sys_task_reward")
public class TaskReward {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("task_name")
    private String taskName;

    @TableField("reward_amount")
    private BigDecimal rewardAmount;

    @TableField("condition_desc")
    private String conditionDesc;

    @TableField("cycle")
    private String cycle;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;
}
