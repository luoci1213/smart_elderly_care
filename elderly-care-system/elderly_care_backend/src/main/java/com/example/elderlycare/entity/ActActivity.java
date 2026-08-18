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
@TableName("act_activity")
public class ActActivity {

    @TableId(value = "activity_id", type = IdType.AUTO)
    private Long activityId;

    @TableField("activity_name")
    private String activityName;

    @TableField("activity_type")
    private String activityType;

    @TableField("activity_date")
    private LocalDate activityDate;

    @TableField("start_time")
    private LocalTime startTime;

    @TableField("end_time")
    private LocalTime endTime;

    @TableField("location")
    private String location;

    @TableField("organizer_id")
    private Long organizerId;

    @TableField("max_participants")
    private Integer maxParticipants;

    @TableField("actual_count")
    private Integer actualCount;

    @TableField("description")
    private String description;

    @TableField("org_id")
    private Long orgId;

    @TableField("status")
    private String status;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
