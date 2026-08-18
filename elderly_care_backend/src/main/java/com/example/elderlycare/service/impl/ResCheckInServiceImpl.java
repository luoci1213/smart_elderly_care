package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.ResCheckIn;
import com.example.elderlycare.mapper.ResCheckInMapper;
import com.example.elderlycare.service.ResCheckInService;
import org.springframework.stereotype.Service;

@Service
public class ResCheckInServiceImpl extends ServiceImpl<ResCheckInMapper, ResCheckIn> implements ResCheckInService {
}
