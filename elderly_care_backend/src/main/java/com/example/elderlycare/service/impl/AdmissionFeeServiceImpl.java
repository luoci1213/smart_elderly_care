package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.AdmissionFee;
import com.example.elderlycare.mapper.AdmissionFeeMapper;
import com.example.elderlycare.service.AdmissionFeeService;
import org.springframework.stereotype.Service;

@Service
public class AdmissionFeeServiceImpl extends ServiceImpl<AdmissionFeeMapper, AdmissionFee> implements AdmissionFeeService {
}
