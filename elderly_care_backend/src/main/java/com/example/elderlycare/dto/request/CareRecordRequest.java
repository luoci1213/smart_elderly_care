package com.example.elderlycare.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class CareRecordRequest {

    @NotNull(message = "老人ID不能为空")
    private Long elderlyId;

    @NotBlank(message = "护理类型不能为空")
    private String taskType;

    @NotBlank(message = "护理标题不能为空")
    private String taskTitle;

    private String taskDescription;

    private LocalDateTime scheduledTime;

    private Long assigneeId;

    private Long createdBy;

    private String completeRemark;
}
