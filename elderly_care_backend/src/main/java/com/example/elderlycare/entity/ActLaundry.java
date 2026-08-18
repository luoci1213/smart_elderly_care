package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("act_laundry")
public class ActLaundry {

    @TableId(value = "laundry_id", type = IdType.AUTO)
    private Long laundryId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("bed_id")
    private Long bedId;

    @TableField("laundry_date")
    private LocalDate laundryDate;

    @TableField("return_date")
    private LocalDate returnDate;

    @TableField("item_count")
    private Integer itemCount;

    @TableField("item_types")
    private String itemTypes;

    @TableField("has_damage")
    private Integer hasDamage;

    @TableField("damage_detail")
    private String damageDetail;

    @TableField("handler_id")
    private Long handlerId;

    @TableField("status")
    private String status;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
