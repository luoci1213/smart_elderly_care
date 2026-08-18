package com.example.elderlycare.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("dty_meal_record")
public class DtyMealRecord {

    @TableId(value = "meal_id", type = IdType.AUTO)
    private Long mealId;

    @TableField("elderly_id")
    private Long elderlyId;

    @TableField("meal_date")
    private LocalDate mealDate;

    @TableField("meal_type")
    private String mealType;

    @TableField("menu_description")
    private String menuDescription;

    @TableField("calories")
    private Integer calories;

    @TableField("is_soft_diet")
    private Integer isSoftDiet;

    @TableField("dietary_note")
    private String dietaryNote;

    @TableField("org_id")
    private Long orgId;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
