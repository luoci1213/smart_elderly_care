package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.FacBed;
import com.example.elderlycare.mapper.FacBedMapper;
import com.example.elderlycare.service.FacBedService;
import org.springframework.stereotype.Service;

@Service
public class FacBedServiceImpl extends ServiceImpl<FacBedMapper, FacBed> implements FacBedService {
}
