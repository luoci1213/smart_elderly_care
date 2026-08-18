package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.QlyEvaluation;
import com.example.elderlycare.mapper.QlyEvaluationMapper;
import com.example.elderlycare.service.QlyEvaluationService;
import org.springframework.stereotype.Service;

@Service
public class QlyEvaluationServiceImpl extends ServiceImpl<QlyEvaluationMapper, QlyEvaluation> implements QlyEvaluationService {
}
