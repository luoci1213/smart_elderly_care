package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.DebtCollection;
import com.example.elderlycare.mapper.DebtCollectionMapper;
import com.example.elderlycare.service.DebtCollectionService;
import org.springframework.stereotype.Service;

@Service
public class DebtCollectionServiceImpl extends ServiceImpl<DebtCollectionMapper, DebtCollection> implements DebtCollectionService {
}
