package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.ElderCarePlan;
import com.example.elderlycare.mapper.ElderCarePlanMapper;
import com.example.elderlycare.service.ElderCarePlanService;
import org.springframework.stereotype.Service;

@Service
public class ElderCarePlanServiceImpl extends ServiceImpl<ElderCarePlanMapper, ElderCarePlan> implements ElderCarePlanService {
}
