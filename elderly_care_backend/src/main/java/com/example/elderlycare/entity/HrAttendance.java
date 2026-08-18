package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Data;

@Data
@TableName("hr_attendance")
public class HrAttendance {

    @TableId(value = "attendance_id", type = IdType.AUTO)
    private Long attendanceId;

    @TableField("user_id")
    private Long userId;

    @TableField("attendance_date")
    private LocalDate attendanceDate;

    @TableField("check_in_time")
    private LocalTime checkInTime;

    @TableField("check_out_time")
    private LocalTime checkOutTime;

    @TableField("attendance_status")
    private String attendanceStatus;

    @TableField("leave_type")
    private String leaveType;

    @TableField("leave_duration")
    private BigDecimal leaveDuration;

    @TableField("org_id")
    private Long orgId;

    @TableField("remark")
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
