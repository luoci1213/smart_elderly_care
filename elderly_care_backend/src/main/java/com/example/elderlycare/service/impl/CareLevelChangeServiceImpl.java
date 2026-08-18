package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.CareLevelChange;
import com.example.elderlycare.mapper.CareLevelChangeMapper;
import com.example.elderlycare.service.CareLevelChangeService;
import org.springframework.stereotype.Service;

@Service
public class CareLevelChangeServiceImpl extends ServiceImpl<CareLevelChangeMapper, CareLevelChange> implements CareLevelChangeService {
}
