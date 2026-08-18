package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("res_elderly")
public class ResElderly {

    @TableId(value = "elderly_id", type = IdType.AUTO)
    private Long elderlyId;

    @TableField("elderly_name")
    private String elderlyName;

    @TableField("gender")
    private String gender;

    @TableField("id_card")
    private String idCard;

    @TableField("birthday")
    private LocalDate birthday;

    @TableField("age")
    private Integer age;

    @TableField("phone")
    private String phone;

    @TableField("marital_status")
    private String maritalStatus;

    @TableField("emergency_contact")
    private String emergencyContact;

    @TableField("emergency_phone")
    private String emergencyPhone;

    @TableField("address_before")
    private String addressBefore;

    @TableField("medical_history")
    private String medicalHistory;

    @TableField("allergy_info")
    private String allergyInfo;

    @TableField("care_level_id")
    private Long careLevelId;

    @TableField("bed_id")
    private Long bedId;

    @TableField("org_id")
    private Long orgId;

    @TableField("branch_id")
    private Long branchId;

    @TableField("check_in_status")
    private String checkInStatus;

    @TableField("check_in_date")
    private LocalDate checkInDate;

    @TableField("check_out_date")
    private LocalDate checkOutDate;

    @TableField("profile_photo")
    private String profilePhoto;

    @TableField("origin_place")
    private String nativePlace;

    @TableField("nation")
    private String ethnicity;

    @TableField("political_status")
    private String politicalStatus;

    @TableField("social_security_no")
    private String socialSecurityNo;

    @TableField("education_level")
    private String educationLevel;

    @TableField("highest_degree")
    private String highestDegree;

    @TableField("household_address")
    private String registeredResidence;

    @TableField("address_before")
    private String currentAddress;

    @TableField("profile_photo_blob")
    private byte[] profilePhotoBlob;

    @TableField("status")
    private Integer status;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
