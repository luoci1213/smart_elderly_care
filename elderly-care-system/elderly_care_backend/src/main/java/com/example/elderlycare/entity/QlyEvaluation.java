package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("qly_evaluation")
public class QlyEvaluation {

    @TableId(value = "eval_id", type = IdType.AUTO)
    private Long evalId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("evaluator_id")
    private Long evaluatorId;

    @TableField("eval_type")
    private String evalType;

    @TableField("eval_score")
    private Integer evalScore;

    @TableField("eval_comment")
    private String evalComment;

    @TableField("eval_date")
    private LocalDate evalDate;

    @TableField("handle_result")
    private String handleResult;

    @TableField("org_id")
    private Long orgId;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
