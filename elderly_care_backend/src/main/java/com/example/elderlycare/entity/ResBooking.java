package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@TableName("res_booking")
public class ResBooking {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long bookingId;

    /** 老人ID */
    @TableField("elderly_id")
    private Long elderlyId;

    /** 老人姓名 */
    @TableField("elderly_name")
    private String elderlyName;

    /** 身份证号 */
    @TableField("id_card")
    private String idCard;

    /** 性别 */
    @TableField("gender")
    private String gender;

    /** 预定床位ID */
    @TableField("bed_id")
    private Long bedId;

    /** 床位号 */
    @TableField("bed_no")
    private String bedNo;

    /** 预定人姓名 */
    @TableField("booker_name")
    private String bookerName;

    /** 联系电话 */
    @TableField("booker_phone")
    private String bookerPhone;

    /** 与老人关系 */
    @TableField("relationship")
    private String relationship;

    /** 开始日期 */
    @TableField("start_date")
    private LocalDate startDate;

    /** 预定时长（月） */
    @TableField("duration_months")
    private Integer durationMonths;

    /** 定金应收 */
    @TableField("deposit_amount")
    private BigDecimal depositAmount;

    /** 状态: PENDING/SUBMITTED/CONFIRMED/CANCELLED/COMPLETED */
    @TableField("status")
    private String status;

    /** 备注 */
    @TableField("remark")
    private String remark;

    /** 老人头像（非持久化，列表展示用） */
    @TableField(exist = false)
    private String avatar;

    /** 预定协议文件列表（非持久化，详情展示用） */
    @TableField(exist = false)
    private List<Map<String, Object>> agreements;
}
