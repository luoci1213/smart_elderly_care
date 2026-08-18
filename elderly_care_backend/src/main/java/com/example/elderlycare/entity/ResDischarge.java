package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("res_discharge")
public class ResDischarge {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("elderly_name")
    private String elderlyName;

    @TableField("id_card")
    private String idCard;

    @TableField("gender")
    private String gender;

    @TableField("bed_id")
    private Long bedId;

    @TableField("bed_no")
    private String bedNo;

    @TableField("room_no")
    private String roomNo;

    @TableField("discharge_reason")
    private String dischargeReason;

    @TableField("expected_date")
    private LocalDate expectedDate;

    @TableField("actual_date")
    private LocalDate actualDate;

    @TableField("status")
    private String status;

    @TableField("applicant_name")
    private String applicantName;

    @TableField("remark")
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
