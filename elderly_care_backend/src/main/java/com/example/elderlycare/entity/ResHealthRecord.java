package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("res_health_record")
public class ResHealthRecord {

    @TableId(value = "record_id", type = IdType.AUTO)
    private Long recordId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("record_type")
    private String recordType;

    @TableField("record_value")
    private String recordValue;

    @TableField("record_unit")
    private String recordUnit;

    @TableField("record_time")
    private LocalDateTime recordTime;

    @TableField("is_abnormal")
    private Integer isAbnormal;

    @TableField("abnormal_remark")
    private String abnormalRemark;

    @TableField("recorded_by")
    private Long recordedBy;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
