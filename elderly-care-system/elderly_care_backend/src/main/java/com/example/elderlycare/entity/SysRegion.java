package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("sys_region")
public class SysRegion {

    @TableId(value = "region_id", type = IdType.AUTO)
    private Long regionId;

    @TableField("region_name")
    private String regionName;

    @TableField("parent_id")
    private Long parentId;

    @TableField("region_level")
    private Integer regionLevel;

    @TableField("region_code")
    private String regionCode;

    @TableField("create_time")
    private LocalDateTime createTime;
}
