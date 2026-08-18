package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.ResAdmission;
import com.example.elderlycare.mapper.ResAdmissionMapper;
import com.example.elderlycare.service.ResAdmissionService;
import org.springframework.stereotype.Service;

@Service
public class ResAdmissionServiceImpl extends ServiceImpl<ResAdmissionMapper, ResAdmission> implements ResAdmissionService {
}
