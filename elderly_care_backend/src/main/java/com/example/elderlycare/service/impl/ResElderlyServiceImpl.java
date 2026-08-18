package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.ResElderly;
import com.example.elderlycare.mapper.ResElderlyMapper;
import com.example.elderlycare.service.ResElderlyService;
import org.springframework.stereotype.Service;

@Service
public class ResElderlyServiceImpl extends ServiceImpl<ResElderlyMapper, ResElderly> implements ResElderlyService {
}
