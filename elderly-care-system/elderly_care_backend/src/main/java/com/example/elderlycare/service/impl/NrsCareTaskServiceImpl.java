package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.NrsCareTask;
import com.example.elderlycare.mapper.NrsCareTaskMapper;
import com.example.elderlycare.service.NrsCareTaskService;
import org.springframework.stereotype.Service;

@Service
public class NrsCareTaskServiceImpl extends ServiceImpl<NrsCareTaskMapper, NrsCareTask> implements NrsCareTaskService {
}
