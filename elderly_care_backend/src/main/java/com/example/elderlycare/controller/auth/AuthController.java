package com.example.elderlycare.controller.auth;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.elderlycare.dto.response.BaseResponse;
import com.example.elderlycare.entity.SysUser;
import com.example.elderlycare.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 统一登录接口：机构端 / 护工端 / 家属端 共用 sys_user 表，
 * 通过 user_type 区分归属端。
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private SysUserService userService;

    /** 登录端 -> 允许的 user_type 集合 */
    private static final Map<String, List<String>> ROLE_TYPES = new HashMap<>();
    private static final Map<String, String> ROLE_LABEL = new HashMap<>();
    static {
        ROLE_TYPES.put("institution", Arrays.asList(
                "PLATFORM_ADMIN", "INST_DIRECTOR", "DIETARY_MANAGER", "DOCTOR",
                "NURSE", "FINANCE_STAFF", "HR_STAFF", "LOGISTICS_MANAGER", "SALES_CONSULTANT"));
        ROLE_TYPES.put("caregiver", Collections.singletonList("CAREGIVER"));
        ROLE_TYPES.put("family", Collections.singletonList("FAMILY"));

        ROLE_LABEL.put("institution", "机构端");
        ROLE_LABEL.put("caregiver", "护工端");
        ROLE_LABEL.put("family", "家属端");
    }

    @PostMapping("/login")
    public BaseResponse<Map<String, Object>> login(@RequestBody Map<String, Object> body) {
        String username = toStr(body.get("username"));
        String password = toStr(body.get("password"));
        String role = toStr(body.get("role"));

        if (username.isEmpty() || password.isEmpty()) {
            return BaseResponse.error("请输入账号和密码");
        }
        List<String> allowedTypes = ROLE_TYPES.get(role);
        if (allowedTypes == null) {
            return BaseResponse.error("未知的登录端");
        }

        // 登录标识同时匹配「用户名」或「手机号」，兼容用户直接输入手机号登录
        QueryWrapper<SysUser> qw = new QueryWrapper<>();
        qw.and(w -> w.eq("username", username).or().eq("phone", username)).last("LIMIT 1");
        SysUser user = userService.getOne(qw);

        if (user == null) {
            return BaseResponse.error("账号或手机号不存在");
        }
        // 密码明文比对（库中为明文存储，与现有约定一致）
        if (!password.equals(user.getPasswordHash())) {
            return BaseResponse.error("密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            return BaseResponse.error("账号已被禁用，请联系管理员");
        }
        if (!allowedTypes.contains(user.getUserType())) {
            String label = ROLE_LABEL.getOrDefault(role, "该");
            return BaseResponse.error("该账号不属于「" + label + "」，请在登录页选择正确的端");
        }

        // 返回脱敏用户信息
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("userType", user.getUserType());
        data.put("role", role);
        data.put("phone", user.getPhone());
        data.put("idCard", user.getIdCard());
        data.put("avatarUrl", user.getAvatarUrl());
        data.put("postTitle", user.getPostTitle());
        data.put("orgId", user.getOrgId());
        data.put("status", user.getStatus());
        return BaseResponse.success(data);
    }

    private static String toStr(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }
}
