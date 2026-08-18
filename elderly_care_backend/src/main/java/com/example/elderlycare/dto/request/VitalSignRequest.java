package com.example.elderlycare.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VitalSignRequest {

    @NotNull(message = "老人ID不能为空")
    private Long elderlyId;

    @NotNull(message = "记录类型不能为空")
    private String recordType;

    @NotNull(message = "记录值不能为空")
    private String recordValue;

    private String recordUnit;

    private LocalDateTime recordTime;

    private Integer isAbnormal;

    private String abnormalRemark;

    private Long recordedBy;
}
