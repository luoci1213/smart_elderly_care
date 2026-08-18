package com.example.elderlycare.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TodayTaskVO {

    private Long taskId;
    private String taskType;
    private String taskTitle;
    private String taskStatus;
    private LocalDateTime scheduledTime;
    private Long elderlyId;
    private String elderlyName;
    private String roomNo;
    private String bedNo;
    private String priority;
}
