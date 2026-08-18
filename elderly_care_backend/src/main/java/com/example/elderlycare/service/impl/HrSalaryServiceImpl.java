package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.HrSalary;
import com.example.elderlycare.mapper.HrSalaryMapper;
import com.example.elderlycare.service.HrSalaryService;
import org.springframework.stereotype.Service;

@Service
public class HrSalaryServiceImpl extends ServiceImpl<HrSalaryMapper, HrSalary> implements HrSalaryService {
}
