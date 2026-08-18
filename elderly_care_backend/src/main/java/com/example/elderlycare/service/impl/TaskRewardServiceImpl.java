package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.TaskReward;
import com.example.elderlycare.mapper.TaskRewardMapper;
import com.example.elderlycare.service.TaskRewardService;
import org.springframework.stereotype.Service;

@Service
public class TaskRewardServiceImpl extends ServiceImpl<TaskRewardMapper, TaskReward> implements TaskRewardService {
}
