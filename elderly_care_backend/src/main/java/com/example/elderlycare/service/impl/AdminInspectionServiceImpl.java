package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.AdminInspection;
import com.example.elderlycare.mapper.AdminInspectionMapper;
import com.example.elderlycare.service.AdminInspectionService;
import org.springframework.stereotype.Service;

@Service
public class AdminInspectionServiceImpl extends ServiceImpl<AdminInspectionMapper, AdminInspection> implements AdminInspectionService {
}
