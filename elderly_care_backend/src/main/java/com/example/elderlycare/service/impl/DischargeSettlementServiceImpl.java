package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.DischargeSettlement;
import com.example.elderlycare.mapper.DischargeSettlementMapper;
import com.example.elderlycare.service.DischargeSettlementService;
import org.springframework.stereotype.Service;

@Service
public class DischargeSettlementServiceImpl extends ServiceImpl<DischargeSettlementMapper, DischargeSettlement> implements DischargeSettlementService {
}
