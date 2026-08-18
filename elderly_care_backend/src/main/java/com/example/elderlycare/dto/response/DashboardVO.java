package com.example.elderlycare.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class DashboardVO {

    private Long pendingApprovalCount;
    private Long pendingTaskCount;
    private Long abnormalCount;
    private Long todayCheckInCount;
    private Long totalElderlyCount;
    private Long totalBedCount;
    private Long occupiedBedCount;
    private List<?> recentMessages;
}
