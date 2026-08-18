package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("res_admin_inspection")
public class AdminInspection {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("inspect_date")
    private LocalDate inspectDate;

    @TableField("inspector")
    private String inspector;

    @TableField("dept_name")
    private String deptName;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("elderly_name")
    private String elderlyName;

    @TableField("content")
    private String content;

    @TableField("problem")
    private String problem;

    @TableField("rectify_measure")
    private String rectifyMeasure;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;

    // 分类查房内容
    @TableField("living_care_overview")
    private String livingCareOverview;

    @TableField("living_care_handling")
    private String livingCareHandling;

    @TableField("medical_care_overview")
    private String medicalCareOverview;

    @TableField("medical_care_handling")
    private String medicalCareHandling;

    @TableField("logistics_overview")
    private String logisticsOverview;

    @TableField("logistics_handling")
    private String logisticsHandling;

    @TableField("safety_overview")
    private String safetyOverview;

    @TableField("safety_handling")
    private String safetyHandling;

    @TableField("suggestion")
    private String suggestion;
}
