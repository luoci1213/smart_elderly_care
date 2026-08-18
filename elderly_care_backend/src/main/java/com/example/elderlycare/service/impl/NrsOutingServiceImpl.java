package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.NrsOuting;
import com.example.elderlycare.mapper.NrsOutingMapper;
import com.example.elderlycare.service.NrsOutingService;
import org.springframework.stereotype.Service;

@Service
public class NrsOutingServiceImpl extends ServiceImpl<NrsOutingMapper, NrsOuting> implements NrsOutingService {
}
