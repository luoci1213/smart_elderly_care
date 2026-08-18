package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("med_medication")
public class MedMedication {

    @TableId(value = "medication_id", type = IdType.AUTO)
    private Long medicationId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("drug_name")
    private String drugName;

    @TableField("drug_spec")
    private String drugSpec;

    @TableField("dosage")
    private String dosage;

    @TableField("dosage_unit")
    private String dosageUnit;

    @TableField("frequency")
    private String frequency;

    @TableField("route")
    private String route;

    @TableField("start_date")
    private LocalDate startDate;

    @TableField("end_date")
    private LocalDate endDate;

    @TableField("purpose")
    private String purpose;

    @TableField("note")
    private String note;

    @TableField("prescribed_by")
    private Long prescribedBy;

    @TableField("status")
    private String status;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
