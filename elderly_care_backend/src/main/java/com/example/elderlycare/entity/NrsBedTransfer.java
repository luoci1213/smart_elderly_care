package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("nrs_bed_transfer")
public class NrsBedTransfer {

    @TableId(value = "transfer_id", type = IdType.AUTO)
    private Long transferId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("from_bed_id")
    private Long fromBedId;

    @TableField("to_bed_id")
    private Long toBedId;

    @TableField("transfer_date")
    private LocalDate transferDate;

    @TableField("transfer_reason")
    private String transferReason;

    @TableField("handler_id")
    private Long handlerId;

    @TableField("remark")
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
