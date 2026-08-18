package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("res_family_contact")
public class ResFamilyContact {

    @TableId(value = "contact_id", type = IdType.AUTO)
    private Long contactId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("family_name")
    private String familyName;

    @TableField("relationship")
    private String relationship;

    @TableField("phone")
    private String phone;

    @TableField("id_card")
    private String idCard;

    @TableField("address")
    private String address;

    @TableField("is_guardian")
    private Integer isGuardian;

    @TableField("is_emergency")
    private Integer isEmergency;

    @TableField("wechat_openid")
    private String wechatOpenid;

    @TableField("user_id")
    private Long userId;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
