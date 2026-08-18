package com.example.elderlycare.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class EvaluationRequest {

    @NotNull(message = "老人ID不能为空")
    private Long elderlyId;

    @NotNull(message = "评价类型不能为空")
    private String evalType;

    @NotNull(message = "评分不能为空")
    private Integer evalScore;

    private String evalComment;

    private LocalDate evalDate;

    private Long evaluatorId;

    private Long orgId;
}
