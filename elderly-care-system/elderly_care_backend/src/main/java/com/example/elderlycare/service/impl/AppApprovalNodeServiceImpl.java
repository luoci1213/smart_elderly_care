package com.example.elderlycare.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.elderlycare.entity.AppApprovalNode;
import com.example.elderlycare.mapper.AppApprovalNodeMapper;
import com.example.elderlycare.service.AppApprovalNodeService;
import org.springframework.stereotype.Service;

@Service
public class AppApprovalNodeServiceImpl extends ServiceImpl<AppApprovalNodeMapper, AppApprovalNode> implements AppApprovalNodeService {
}
