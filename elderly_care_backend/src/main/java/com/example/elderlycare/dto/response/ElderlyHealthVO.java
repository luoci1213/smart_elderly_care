package com.example.elderlycare.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class ElderlyHealthVO {

    private Long elderlyId;
    private String elderlyName;
    private String gender;
    private Integer age;
    private String careLevelName;
    private String bedNo;
    private String roomNo;
    private String medicalHistory;
    private String allergyInfo;
    private List<?> vitalSigns;
    private List<?> medications;
    private List<?> careRecords;
}
