package com.example.elderlycare.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AbnormalReportRequest {

    @NotNull(message = "老人ID不能为空")
    private Long elderlyId;

    @NotBlank(message = "异常类型不能为空")
    private String relatedType;

    @NotBlank(message = "异常描述不能为空")
    private String applyReason;

    private Long applicantId;

    private Long orgId;
}
