package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.ActActivity;
import com.example.elderlycare.mapper.ActActivityMapper;
import com.example.elderlycare.service.ActActivityService;
import org.springframework.stereotype.Service;

@Service
public class ActActivityServiceImpl extends ServiceImpl<ActActivityMapper, ActActivity> implements ActActivityService {
}
