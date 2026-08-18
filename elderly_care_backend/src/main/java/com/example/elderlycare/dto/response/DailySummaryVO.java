package com.example.elderlycare.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class DailySummaryVO {

    private Long elderlyId;
    private String elderlyName;
    private LocalDate summaryDate;
    private String dietSummary;
    private String sleepSummary;
    private String activitySummary;
    private String moodSummary;
    private List<?> careRecords;
    private List<?> vitalSigns;
}
