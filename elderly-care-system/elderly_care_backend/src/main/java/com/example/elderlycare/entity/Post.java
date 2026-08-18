package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_post")
public class Post {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("post_name")
    private String postName;

    @TableField("post_code")
    private String postCode;

    @TableField("dept_id")
    private Long deptId;

    @TableField("sort")
    private Integer sort;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;
}
