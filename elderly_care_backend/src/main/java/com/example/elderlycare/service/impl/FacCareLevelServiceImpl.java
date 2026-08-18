package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.FacCareLevel;
import com.example.elderlycare.mapper.FacCareLevelMapper;
import com.example.elderlycare.service.FacCareLevelService;
import org.springframework.stereotype.Service;

@Service
public class FacCareLevelServiceImpl extends ServiceImpl<FacCareLevelMapper, FacCareLevel> implements FacCareLevelService {
}
