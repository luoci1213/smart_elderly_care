package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("res_elder_file")
public class ResElderFile {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 老人ID */
    @TableField("elderly_id")
    private Long elderlyId;

    /** 文档类型键，如 application_form / service_contract 等 */
    @TableField("doc_key")
    private String docKey;

    /** 原始文件名 */
    @TableField("file_name")
    private String fileName;

    /** 文件访问路径，如 /uploads/xxx.png */
    @TableField("file_url")
    private String fileUrl;

    /** 上传人 */
    @TableField("uploader")
    private String uploader;

    /** 上传时间 */
    @TableField("uploaded_at")
    private LocalDateTime uploadedAt;

    /** 逻辑删除标记（全局配置字段 deleted） */
    @TableField("deleted")
    private Integer deleted;
}
