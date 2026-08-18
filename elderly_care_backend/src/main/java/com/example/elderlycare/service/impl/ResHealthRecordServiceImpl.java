package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.ResHealthRecord;
import com.example.elderlycare.mapper.ResHealthRecordMapper;
import com.example.elderlycare.service.ResHealthRecordService;
import org.springframework.stereotype.Service;

@Service
public class ResHealthRecordServiceImpl extends ServiceImpl<ResHealthRecordMapper, ResHealthRecord> implements ResHealthRecordService {
}
