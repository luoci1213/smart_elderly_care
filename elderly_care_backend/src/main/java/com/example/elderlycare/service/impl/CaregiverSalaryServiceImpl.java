package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.CaregiverSalary;
import com.example.elderlycare.mapper.CaregiverSalaryMapper;
import com.example.elderlycare.service.CaregiverSalaryService;
import org.springframework.stereotype.Service;

@Service
public class CaregiverSalaryServiceImpl extends ServiceImpl<CaregiverSalaryMapper, CaregiverSalary> implements CaregiverSalaryService {
}
