package com.example.elderlycare.controller.web.operation;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.elderlycare.dto.request.PageRequest;
import com.example.elderlycare.dto.response.BaseResponse;
import com.example.elderlycare.dto.response.PageResponse;
import com.example.elderlycare.entity.*;
import com.example.elderlycare.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 运营端（WEB）— 平台方接口
 */
@RestController
@RequestMapping("/web/operation")
public class OperationController {

    @Autowired private SysUserService userService;
    @Autowired private SysOrganizationService organizationService;
    @Autowired private SysDataDictService dataDictService;
    @Autowired private SysMessageService messageService;
    @Autowired private FinTransactionService transactionService;
    @Autowired private ResElderlyService elderlyService;
    @Autowired private NrsCareTaskService careTaskService;
    @Autowired private QlyEvaluationService evaluationService;
    @Autowired private AppApprovalService approvalService;
    @Autowired private SysRegionService regionService;
    @Autowired private SysRoleService roleService;
    @Autowired private SysUserRoleService userRoleService;

    // ====================== 1. 租户管理 ======================

    @GetMapping("/tenant/list")
    public BaseResponse<PageResponse<SysUser>> listTenants(@RequestParam(required = false) String keyword,
                                                            @RequestParam(required = false) Integer status,
                                                            PageRequest page) {
        QueryWrapper<SysUser> qw = new QueryWrapper<>();
        qw.eq("user_type", "TENANT");
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like("username", keyword).or().like("real_name", keyword).or().like("phone", keyword));
        }
        if (status != null) qw.eq("status", status);
        return BaseResponse.success(PageResponse.of(userService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/tenant")
    public BaseResponse<Long> saveTenant(@RequestBody SysUser entity) {
        entity.setUserType("TENANT");
        userService.save(entity);
        return BaseResponse.success(entity.getUserId());
    }

    @PutMapping("/tenant/{id}/status")
    public BaseResponse<Boolean> updateTenantStatus(@PathVariable Long id, @RequestParam Integer status) {
        SysUser entity = new SysUser();
        entity.setUserId(id);
        entity.setStatus(status);
        return BaseResponse.success(userService.updateById(entity));
    }

    // ====================== 2. 机构管理 ======================

    @GetMapping("/org/list")
    public BaseResponse<PageResponse<SysOrganization>> listOrgs(@RequestParam(required = false) String keyword,
                                                                 @RequestParam(required = false) String adminName,
                                                                 @RequestParam(required = false) Integer status,
                                                                 @RequestParam(required = false) String orgLevel,
                                                                 PageRequest page) {
        QueryWrapper<SysOrganization> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) qw.like("org_name", keyword);
        if (adminName != null && !adminName.isEmpty()) qw.like("contact_person", adminName);
        if (status != null) qw.eq("status", status);
        if (orgLevel != null && !orgLevel.isEmpty()) qw.eq("org_level", orgLevel);
        qw.orderByDesc("org_id");
        return BaseResponse.success(PageResponse.of(organizationService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/org")
    public BaseResponse<Long> saveOrg(@RequestBody SysOrganization entity) {
        // 自动生成机构编码
        if (entity.getOrgCode() == null || entity.getOrgCode().isEmpty()) {
            entity.setOrgCode("ORG" + System.currentTimeMillis());
        }
        // 默认状态
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        organizationService.save(entity);
        return BaseResponse.success(entity.getOrgId());
    }

    @PutMapping("/org/{id}")
    public BaseResponse<Boolean> updateOrg(@PathVariable Long id, @RequestBody SysOrganization entity) {
        entity.setOrgId(id);
        return BaseResponse.success(organizationService.updateById(entity));
    }

    @DeleteMapping("/org/{id}")
    public BaseResponse<Boolean> deleteOrg(@PathVariable Long id) {
        return BaseResponse.success(organizationService.removeById(id));
    }

    /**
     * 文件上传（图片）
     */
    @PostMapping("/upload")
    public BaseResponse<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return BaseResponse.error(400, "文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String allowTypes = ".jpg,.jpeg,.png,.gif,.webp,.pdf,.doc,.docx";
        if (!allowTypes.contains(ext.toLowerCase())) {
            return BaseResponse.error(400, "仅支持 jpg/png/gif/webp 格式");
        }
        String uploadDir = System.getProperty("user.dir") + "/uploads/";
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();
        String fileName = System.currentTimeMillis() + "_" + (int)(Math.random() * 10000) + ext;
        try {
            file.transferTo(new File(uploadDir + fileName));
            return BaseResponse.success("/uploads/" + fileName);
        } catch (IOException e) {
            e.printStackTrace();
            return BaseResponse.error(500, "文件上传失败");
        }
    }

    @PutMapping("/org/{id}/status")
    public BaseResponse<Boolean> updateOrgStatus(@PathVariable Long id, @RequestParam Integer status) {
        SysOrganization entity = new SysOrganization();
        entity.setOrgId(id);
        entity.setStatus(status);
        return BaseResponse.success(organizationService.updateById(entity));
    }

    @GetMapping("/region/list")
    public BaseResponse<List<SysRegion>> listRegions(@RequestParam(required = false) Long parentId) {
        QueryWrapper<SysRegion> qw = new QueryWrapper<>();
        if (parentId != null) {
            qw.eq("parent_id", parentId);
        } else {
            qw.eq("region_level", 1);
        }
        qw.orderByAsc("region_id");
        return BaseResponse.success(regionService.list(qw));
    }

    /** 省市级联树（用于 cascader 地址选择）：[{value,label,children:[{value,label}]}] */
    @GetMapping("/region/tree")
    public BaseResponse<List<Map<String, Object>>> regionTree() {
        QueryWrapper<SysRegion> qw = new QueryWrapper<>();
        qw.eq("region_level", 1);
        qw.orderByAsc("region_id");
        List<SysRegion> provinces = regionService.list(qw);
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysRegion p : provinces) {
            Map<String, Object> node = new HashMap<>();
            node.put("value", p.getRegionName());
            node.put("label", p.getRegionName());
            QueryWrapper<SysRegion> cqw = new QueryWrapper<>();
            cqw.eq("parent_id", p.getRegionId());
            cqw.orderByAsc("region_id");
            List<Map<String, Object>> children = new ArrayList<>();
            for (SysRegion c : regionService.list(cqw)) {
                Map<String, Object> child = new HashMap<>();
                child.put("value", c.getRegionName());
                child.put("label", c.getRegionName());
                children.add(child);
            }
            node.put("children", children);
            result.add(node);
        }
        return BaseResponse.success(result);
    }

    // ====================== 2.1 账号管理 ======================

    @GetMapping("/account/list")
    public BaseResponse<PageResponse<Map<String, Object>>> listAccounts(@RequestParam(required = false) String keyword,
                                                                         @RequestParam(required = false) String roleName,
                                                                         PageRequest page) {
        QueryWrapper<SysUser> qw = new QueryWrapper<>();
        qw.ne("user_type", "TENANT");
        qw.orderByDesc("created_at");
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like("username", keyword).or().like("real_name", keyword).or().like("phone", keyword));
        }
        Page<SysUser> pg = userService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw);
        // 关联角色名（单角色：取第一个）
        Map<Long, String> roleNameMap = new HashMap<>();
        if (pg.getRecords().size() > 0) {
            List<Long> uids = new ArrayList<>();
            for (SysUser u : pg.getRecords()) uids.add(u.getUserId());
            QueryWrapper<SysUserRole> ur = new QueryWrapper<>();
            ur.in("user_id", uids);
            List<Map<String, Object>> rows = userRoleService.listMaps(ur);
            for (Map<String, Object> r : rows) {
                roleNameMap.put(((Number) r.get("user_id")).longValue(), String.valueOf(r.get("role_id")));
            }
            // 角色ID → 角色名
            QueryWrapper<SysRole> rqw = new QueryWrapper<>();
            if (!roleNameMap.isEmpty()) rqw.in("role_id", roleNameMap.values());
            Map<String, String> idNameMap = new HashMap<>();
            for (SysRole role : roleService.list(rqw)) {
                idNameMap.put(String.valueOf(role.getRoleId()), role.getRoleName());
            }
            for (Map.Entry<Long, String> e : roleNameMap.entrySet()) {
                roleNameMap.put(e.getKey(), idNameMap.getOrDefault(e.getValue(), "-"));
            }
        }
        // 转为前端需要的字段
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysUser u : pg.getRecords()) {
            Map<String, Object> m = new HashMap<>();
            m.put("userId", u.getUserId());
            m.put("realName", u.getRealName());
            m.put("phone", u.getPhone());
            m.put("username", u.getUsername());
            m.put("password", u.getPasswordHash() != null ? u.getPasswordHash() : "");
            m.put("roleName", roleNameMap.getOrDefault(u.getUserId(), "-"));
            m.put("createdByName", u.getCreatedByName() != null ? u.getCreatedByName() : "-");
            m.put("createdAt", u.getCreatedAt());
            result.add(m);
        }
        // 角色筛选
        if (roleName != null && !roleName.isEmpty()) {
            result.removeIf(m -> !roleName.equals(String.valueOf(m.get("roleName"))));
        }
        PageResponse<Map<String, Object>> resp = new PageResponse<>();
        resp.setTotal(pg.getTotal());
        resp.setPages(pg.getPages());
        resp.setCurrent(pg.getCurrent());
        resp.setSize(pg.getSize());
        resp.setRecords(result);
        return BaseResponse.success(resp);
    }

    @PostMapping("/account")
    public BaseResponse<Long> saveAccount(@RequestBody Map<String, Object> body) {
        String realName = (String) body.get("realName");
        String phone = (String) body.get("phone");
        String username = (String) body.get("username");
        String password = (String) body.get("password");
        Long roleId = body.get("roleId") != null ? Long.valueOf(body.get("roleId").toString()) : null;

        // 检查账号是否已存在
        QueryWrapper<SysUser> checkQw = new QueryWrapper<>();
        checkQw.eq("username", username);
        if (userService.count(checkQw) > 0) {
            return BaseResponse.error(400, "账号已存在");
        }

        SysUser user = new SysUser();
        user.setRealName(realName);
        user.setPhone(phone);
        user.setUsername(username);
        user.setPasswordHash(password); // 明文存储（实际应加密）
        user.setUserType("STAFF");
        user.setStatus(1);
        // 设置创建人
        if (body.get("createdByName") != null) {
            user.setCreatedByName((String) body.get("createdByName"));
        }
        userService.save(user);

        // 绑定角色
        if (roleId != null) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(user.getUserId());
            ur.setRoleId(roleId);
            userRoleService.save(ur);
        }
        return BaseResponse.success(user.getUserId());
    }

    @PutMapping("/account/{id}")
    public BaseResponse<Boolean> updateAccount(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        SysUser user = userService.getById(id);
        if (user == null) return BaseResponse.error(404, "账号不存在");

        if (body.containsKey("realName")) user.setRealName((String) body.get("realName"));
        if (body.containsKey("phone")) user.setPhone((String) body.get("phone"));
        if (body.containsKey("username")) user.setUsername((String) body.get("username"));
        if (body.containsKey("password") && body.get("password") != null && !((String) body.get("password")).isEmpty()) {
            user.setPasswordHash((String) body.get("password"));
        }

        userService.updateById(user);

        // 更新角色绑定
        if (body.containsKey("roleId")) {
            Long roleId = body.get("roleId") != null ? Long.valueOf(body.get("roleId").toString()) : null;
            QueryWrapper<SysUserRole> delQw = new QueryWrapper<>();
            delQw.eq("user_id", id);
            userRoleService.remove(delQw);
            if (roleId != null) {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(id);
                ur.setRoleId(roleId);
                userRoleService.save(ur);
            }
        }
        return BaseResponse.success(true);
    }

    @DeleteMapping("/account/{id}")
    public BaseResponse<Boolean> deleteAccount(@PathVariable Long id) {
        // 删除角色关联
        QueryWrapper<SysUserRole> delQw = new QueryWrapper<>();
        delQw.eq("user_id", id);
        userRoleService.remove(delQw);
        userService.removeById(id);
        return BaseResponse.success(true);
    }

    @GetMapping("/role/list")
    public BaseResponse<PageResponse<Map<String, Object>>> listRoles(@RequestParam(required = false) String keyword,
                                                                       PageRequest page) {
        QueryWrapper<SysRole> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) qw.like("role_name", keyword);
        qw.orderByDesc("role_id");
        Page<SysRole> pg = roleService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw);
        // 关联账号数
        QueryWrapper<SysUserRole> ur = new QueryWrapper<>();
        ur.select("role_id, count(*) as cnt");
        ur.groupBy("role_id");
        Map<Long, Long> countMap = new HashMap<>();
        for (Map<String, Object> r : userRoleService.listMaps(ur)) {
            countMap.put(((Number) r.get("role_id")).longValue(), ((Number) r.get("cnt")).longValue());
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysRole r : pg.getRecords()) {
            Map<String, Object> m = new HashMap<>();
            m.put("roleId", r.getRoleId());
            m.put("roleName", r.getRoleName());
            m.put("roleDescription", r.getRoleDescription() != null ? r.getRoleDescription() : "");
            m.put("accountCount", countMap.getOrDefault(r.getRoleId(), 0L));
            m.put("creatorName", "系统");
            m.put("createdAt", r.getCreatedAt());
            result.add(m);
        }
        PageResponse<Map<String, Object>> resp = new PageResponse<>();
        resp.setTotal(pg.getTotal());
        resp.setPages(pg.getPages());
        resp.setCurrent(pg.getCurrent());
        resp.setSize(pg.getSize());
        resp.setRecords(result);
        return BaseResponse.success(resp);
    }

    @PostMapping("/role")
    public BaseResponse<Long> saveRole(@RequestBody Map<String, Object> body) {
        String roleName = (String) body.get("roleName");
        String permissions = joinPermissions(body.get("permissions"));
        if (roleName == null || roleName.trim().isEmpty()) {
            return BaseResponse.error(400, "角色名称不能为空");
        }
        // 检查角色名是否已存在
        QueryWrapper<SysRole> checkQw = new QueryWrapper<>();
        checkQw.eq("role_name", roleName.trim());
        if (roleService.count(checkQw) > 0) {
            return BaseResponse.error(400, "角色名称已存在");
        }
        SysRole role = new SysRole();
        role.setRoleName(roleName.trim());
        role.setRoleCode("ROLE_" + System.currentTimeMillis());
        role.setRoleDescription(permissions); // 权限以逗号拼接存储
        role.setStatus(1);
        roleService.save(role);
        return BaseResponse.success(role.getRoleId());
    }

    @PutMapping("/role/{id}")
    public BaseResponse<Boolean> updateRole(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        SysRole role = roleService.getById(id);
        if (role == null) return BaseResponse.error(404, "角色不存在");
        if (body.containsKey("roleName")) role.setRoleName((String) body.get("roleName"));
        if (body.containsKey("permissions")) {
            role.setRoleDescription(joinPermissions(body.get("permissions")));
        }
        roleService.updateById(role);
        return BaseResponse.success(true);
    }

    /** 将前端传来的权限数组/字符串统一转为逗号拼接 */
    private String joinPermissions(Object perms) {
        if (perms == null) return "";
        if (perms instanceof List) {
            StringBuilder sb = new StringBuilder();
            for (Object o : (List<?>) perms) {
                if (sb.length() > 0) sb.append(",");
                sb.append(o.toString());
            }
            return sb.toString();
        }
        return perms.toString();
    }

    @DeleteMapping("/role/{id}")
    public BaseResponse<Boolean> deleteRole(@PathVariable Long id) {
        // 检查是否有关联账号
        QueryWrapper<SysUserRole> qw = new QueryWrapper<>();
        qw.eq("role_id", id);
        if (userRoleService.count(qw) > 0) {
            return BaseResponse.error(400, "该角色下有关联账号，无法删除");
        }
        roleService.removeById(id);
        return BaseResponse.success(true);
    }

    // ====================== 3. 平台运营数据 ======================

    @GetMapping("/dashboard")
    public BaseResponse<Map<String, Object>> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("tenantCount", userService.count(new QueryWrapper<SysUser>().eq("user_type", "TENANT")));
        data.put("orgCount", organizationService.count());
        data.put("elderlyCount", elderlyService.count());
        data.put("caregiverCount", userService.count(new QueryWrapper<SysUser>().eq("user_type", "CAREGIVER")));

        // 计算平台总营收
        QueryWrapper<FinTransaction> qw = new QueryWrapper<>();
        qw.select("transaction_type, sum(amount) as total");
        qw.groupBy("transaction_type");
        Map<String, BigDecimal> amountMap = new HashMap<>();
        for (Map<String, Object> row : transactionService.listMaps(qw)) {
            amountMap.put(String.valueOf(row.get("transaction_type")), (BigDecimal) row.get("total"));
        }
        data.put("amountStats", amountMap);
        return BaseResponse.success(data);
    }

    @GetMapping("/org-ranking")
    public BaseResponse<List<Map<String, Object>>> orgRanking(@RequestParam(required = false, defaultValue = "10") Integer limit) {
        QueryWrapper<SysOrganization> qw = new QueryWrapper<>();
        qw.orderByDesc("created_at");
        qw.last("limit " + limit);
        return BaseResponse.success(organizationService.listMaps(qw));
    }

    // ====================== 4. 财务管理 ======================

    @GetMapping("/transaction/list")
    public BaseResponse<PageResponse<FinTransaction>> listTransactions(@RequestParam(required = false) Long orgId,
                                                                        @RequestParam(required = false) String transactionType,
                                                                        PageRequest page) {
        QueryWrapper<FinTransaction> qw = new QueryWrapper<>();
        if (orgId != null) qw.eq("org_id", orgId);
        if (transactionType != null && !transactionType.isEmpty()) qw.eq("transaction_type", transactionType);
        qw.orderByDesc("transaction_date");
        return BaseResponse.success(PageResponse.of(transactionService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @GetMapping("/transaction/reconciliation")
    public BaseResponse<Map<String, Object>> reconciliation() {
        Map<String, Object> data = new HashMap<>();
        QueryWrapper<FinTransaction> qw = new QueryWrapper<>();
        qw.select("count(*) as cnt, sum(amount) as total");
        Map<String, Object> total = transactionService.getMap(qw);
        data.put("totalCount", total.get("cnt"));
        data.put("totalAmount", total.get("total"));
        return BaseResponse.success(data);
    }

    @PostMapping("/transaction")
    public BaseResponse<Long> saveTransaction(@RequestBody FinTransaction entity) {
        transactionService.save(entity);
        return BaseResponse.success(entity.getTransactionId());
    }

    // ====================== 5. 套餐/服务包管理 ======================

    // 套餐使用 SysOrganization 的 tenant_package 字段模拟，实际应新建表
    @GetMapping("/package/list")
    public BaseResponse<List<Map<String, Object>>> packageList() {
        QueryWrapper<SysOrganization> qw = new QueryWrapper<>();
        qw.isNotNull("tenant_package");
        qw.select("tenant_package, count(*) as org_count");
        qw.groupBy("tenant_package");
        List<Map<String, Object>> rows = organizationService.listMaps(qw);
        // 转换为前端驼峰字段 orgCount
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new HashMap<>();
            item.put("tenantPackage", row.get("tenant_package"));
            item.put("orgCount", row.get("org_count"));
            result.add(item);
        }
        return BaseResponse.success(result);
    }

    // ====================== 6. 系统配置 ======================

    @GetMapping("/dict/list")
    public BaseResponse<PageResponse<SysDataDict>> listDicts(@RequestParam(required = false) String dictType,
                                                              PageRequest page) {
        QueryWrapper<SysDataDict> qw = new QueryWrapper<>();
        if (dictType != null && !dictType.isEmpty()) qw.eq("dict_type", dictType);
        qw.orderByDesc("dict_id");
        return BaseResponse.success(PageResponse.of(dataDictService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/dict")
    public BaseResponse<Long> saveDict(@RequestBody SysDataDict entity) {
        dataDictService.save(entity);
        return BaseResponse.success(entity.getDictId());
    }

    @PutMapping("/dict/{id}")
    public BaseResponse<Boolean> updateDict(@PathVariable Long id, @RequestBody SysDataDict entity) {
        entity.setDictId(id);
        return BaseResponse.success(dataDictService.updateById(entity));
    }

    @DeleteMapping("/dict/{id}")
    public BaseResponse<Boolean> deleteDict(@PathVariable Long id) {
        return BaseResponse.success(dataDictService.removeById(id));
    }

    // ====================== 7. 公告与帮助 ======================

    @GetMapping("/notice/list")
    public BaseResponse<PageResponse<SysMessage>> listNotices(@RequestParam(required = false) String msgType,
                                                               PageRequest page) {
        QueryWrapper<SysMessage> qw = new QueryWrapper<>();
        qw.isNull("receiver_id");
        if (msgType != null && !msgType.isEmpty()) qw.eq("msg_type", msgType);
        qw.orderByDesc("created_at");
        return BaseResponse.success(PageResponse.of(messageService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/notice")
    public BaseResponse<Long> saveNotice(@RequestBody SysMessage entity) {
        entity.setReceiverId(null);
        messageService.save(entity);
        return BaseResponse.success(entity.getMsgId());
    }

    @PutMapping("/notice/{id}")
    public BaseResponse<Boolean> updateNotice(@PathVariable Long id, @RequestBody SysMessage entity) {
        entity.setMsgId(id);
        return BaseResponse.success(messageService.updateById(entity));
    }

    @DeleteMapping("/notice/{id}")
    public BaseResponse<Boolean> deleteNotice(@PathVariable Long id) {
        return BaseResponse.success(messageService.removeById(id));
    }

    // ====================== 8. 数据监控 ======================

    @GetMapping("/monitor/approval-pending")
    public BaseResponse<Long> pendingApprovalCount() {
        return BaseResponse.success(approvalService.count(new QueryWrapper<AppApproval>().eq("status", "PENDING")));
    }

    @GetMapping("/monitor/task-stats")
    public BaseResponse<Map<String, Object>> taskStats() {
        Map<String, Object> data = new HashMap<>();
        QueryWrapper<NrsCareTask> qw = new QueryWrapper<>();
        qw.select("task_status, count(*) as cnt");
        qw.groupBy("task_status");
        data.put("careTaskStatus", careTaskService.listMaps(qw));
        data.put("evaluationCount", evaluationService.count());
        return BaseResponse.success(data);
    }
}
