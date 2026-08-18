package com.example.elderlycare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.elderlycare.entity.DtyIngredient;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface DtyIngredientMapper extends BaseMapper<DtyIngredient> {

    @Select("${sql}")
    List<Map<String, Object>> selectListBySql(@Param("sql") String sql);

    @Update("${sql}")
    int executeSql(@Param("sql") String sql);
}
