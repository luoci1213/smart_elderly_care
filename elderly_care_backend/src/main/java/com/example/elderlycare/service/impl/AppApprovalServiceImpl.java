package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.AppApproval;
import com.example.elderlycare.mapper.AppApprovalMapper;
import com.example.elderlycare.service.AppApprovalService;
import org.springframework.stereotype.Service;

@Service
public class AppApprovalServiceImpl extends ServiceImpl<AppApprovalMapper, AppApproval> implements AppApprovalService {
}
