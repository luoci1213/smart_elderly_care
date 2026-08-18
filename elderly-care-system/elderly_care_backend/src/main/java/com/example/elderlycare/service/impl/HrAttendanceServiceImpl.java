package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.HrAttendance;
import com.example.elderlycare.mapper.HrAttendanceMapper;
import com.example.elderlycare.service.HrAttendanceService;
import org.springframework.stereotype.Service;

@Service
public class HrAttendanceServiceImpl extends ServiceImpl<HrAttendanceMapper, HrAttendance> implements HrAttendanceService {
}
