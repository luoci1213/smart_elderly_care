package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.SysOrganization;
import com.example.elderlycare.mapper.SysOrganizationMapper;
import com.example.elderlycare.service.SysOrganizationService;
import org.springframework.stereotype.Service;

@Service
public class SysOrganizationServiceImpl extends ServiceImpl<SysOrganizationMapper, SysOrganization> implements SysOrganizationService {
}
