package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("nrs_care_task")
public class NrsCareTask {

    @TableId(value = "task_id", type = IdType.AUTO)
    private Long taskId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("task_type")
    private String taskType;

    @TableField("task_title")
    private String taskTitle;

    @TableField("task_description")
    private String taskDescription;

    @TableField("scheduled_time")
    private LocalDateTime scheduledTime;

    @TableField("assignee_id")
    private Long assigneeId;

    @TableField("priority")
    private String priority;

    @TableField("task_status")
    private String taskStatus;

    @TableField("completed_at")
    private LocalDateTime completedAt;

    @TableField("complete_remark")
    private String completeRemark;

    @TableField("created_by")
    private Long createdBy;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
