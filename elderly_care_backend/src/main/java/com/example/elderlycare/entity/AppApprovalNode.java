package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("app_approval_node")
public class AppApprovalNode {

    @TableId(value = "node_id", type = IdType.AUTO)
    private Long nodeId;

    @TableField("approval_id")
    private Long approvalId;

    @TableField("level_no")
    private Integer levelNo;

    @TableField("approver_id")
    private Long approverId;

    @TableField("approver_name")
    private String approverName;

    @TableField("node_status")
    private String nodeStatus;

    @TableField("opinion")
    private String opinion;

    @TableField("action_time")
    private LocalDateTime actionTime;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
