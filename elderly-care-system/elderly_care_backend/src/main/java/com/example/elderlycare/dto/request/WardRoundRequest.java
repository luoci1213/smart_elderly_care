package com.example.elderlycare.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class WardRoundRequest {

    @NotNull(message = "老人ID不能为空")
    private Long elderlyId;

    private Long bedId;

    @NotNull(message = "查房日期不能为空")
    private LocalDate roundDate;

    @NotNull(message = "查房时间不能为空")
    private LocalTime roundTime;

    private String roundType;

    private String generalCondition;

    private String complaint;

    private String advice;

    private Long doctorId;
}
