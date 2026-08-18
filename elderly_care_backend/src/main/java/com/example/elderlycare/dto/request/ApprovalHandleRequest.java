package com.example.elderlycare.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ApprovalHandleRequest {

    @NotNull(message = "审批ID不能为空")
    private Long approvalId;

    @NotBlank(message = "处理意见不能为空")
    private String opinion;

    private Long approverId;

    private String status;
}
