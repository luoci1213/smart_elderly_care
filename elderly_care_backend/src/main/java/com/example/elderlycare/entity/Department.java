package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_department")
public class Department {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("dept_name")
    private String deptName;

    @TableField("parent_id")
    private Long parentId;

    @TableField("leader")
    private String leader;

    @TableField("phone")
    private String phone;

    @TableField("sort")
    private Integer sort;

    @TableField("status")
    private String status;

    @TableField("remark")
    private String remark;
}
