package com.example.elderlycare.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class BindElderlyRequest {

    @NotBlank(message = "老人姓名不能为空")
    private String elderlyName;

    private String idCard;

    @NotNull(message = "机构ID不能为空")
    private Long orgId;

    private String familyName;

    private String relationship;

    private String phone;

    private String wechatOpenid;
}
