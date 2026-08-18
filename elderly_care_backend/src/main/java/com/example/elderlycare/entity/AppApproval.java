package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("app_approval")
public class AppApproval {

    @TableId(value = "approval_id", type = IdType.AUTO)
    private Long approvalId;

    @TableField("approval_no")
    private String approvalNo;

    @TableField("approval_type")
    private String approvalType;

    @TableField("title")
    private String title;

    @TableField("applicant_id")
    private Long applicantId;

    @TableField("apply_date")
    private LocalDate applyDate;

    @TableField("current_level")
    private Integer currentLevel;

    @TableField("total_levels")
    private Integer totalLevels;

    @TableField("status")
    private String status;

    @TableField("related_type")
    private String relatedType;

    @TableField("related_id")
    private Long relatedId;

    @TableField("apply_reason")
    private String applyReason;

    @TableField("final_opinion")
    private String finalOpinion;

    @TableField("org_id")
    private Long orgId;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
