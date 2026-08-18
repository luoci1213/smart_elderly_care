package com.example.elderlycare.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class VisitRequest {

    @NotNull(message = "老人ID不能为空")
    private Long elderlyId;

    @NotNull(message = "探望时间不能为空")
    private LocalDateTime visitTime;

    private String accompanyPerson;

    private String remark;

    private Long familyUserId;
}
