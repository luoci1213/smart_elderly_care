package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.MktLead;
import com.example.elderlycare.mapper.MktLeadMapper;
import com.example.elderlycare.service.MktLeadService;
import org.springframework.stereotype.Service;

@Service
public class MktLeadServiceImpl extends ServiceImpl<MktLeadMapper, MktLead> implements MktLeadService {
}
