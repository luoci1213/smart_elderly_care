package com.example.elderlycare.dto.response;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ScheduleVO {

    private LocalDate workDate;
    private String shiftName;
    private String floorNo;
    private List<Long> elderlyIds;
    private List<String> elderlyNames;
}
