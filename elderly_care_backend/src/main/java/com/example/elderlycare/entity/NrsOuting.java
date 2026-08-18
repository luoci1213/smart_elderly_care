package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Data;

@Data
@TableName("nrs_outing")
public class NrsOuting {

    @TableId(value = "outing_id", type = IdType.AUTO)
    private Long outingId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("outing_date")
    private LocalDate outingDate;

    @TableField("end_date")
    private LocalDate endDate;

    @TableField("outing_time")
    private LocalTime outingTime;

    @TableField("expected_return")
    private LocalDateTime expectedReturn;

    @TableField("actual_return")
    private LocalDateTime actualReturn;

    @TableField("outing_reason")
    private String outingReason;

    @TableField("accompany_person")
    private String accompanyPerson;

    @TableField("accompany_type")
    private String accompanyType;

    @TableField("accompany_name")
    private String accompanyName;

    @TableField("accompany_phone")
    private String accompanyPhone;

    @TableField("accompany_address")
    private String accompanyAddress;

    @TableField("approved_by")
    private Long approvedBy;

    @TableField("status")
    private String status;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
