package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.MedMedication;
import com.example.elderlycare.mapper.MedMedicationMapper;
import com.example.elderlycare.service.MedMedicationService;
import org.springframework.stereotype.Service;

@Service
public class MedMedicationServiceImpl extends ServiceImpl<MedMedicationMapper, MedMedication> implements MedMedicationService {
}
