package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.ElderSchedule;
import com.example.elderlycare.mapper.ElderScheduleMapper;
import com.example.elderlycare.service.ElderScheduleService;
import org.springframework.stereotype.Service;

@Service
public class ElderScheduleServiceImpl extends ServiceImpl<ElderScheduleMapper, ElderSchedule> implements ElderScheduleService {
}
