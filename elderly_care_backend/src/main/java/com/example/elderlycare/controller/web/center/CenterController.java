package com.example.elderlycare.controller.web.center;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.elderlycare.dto.request.PageRequest;
import com.example.elderlycare.dto.response.BaseResponse;
import com.example.elderlycare.dto.response.PageResponse;
import com.example.elderlycare.entity.*;
import com.example.elderlycare.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 机构中心端（WEB）— 连锁机构中心接口
 */
@RestController
@RequestMapping("/web/center")
public class CenterController {

    @Autowired private SysOrganizationService organizationService;
    @Autowired private SysUserService userService;
    @Autowired private FacCareLevelService careLevelService;
    @Autowired private FacBedService bedService;
    @Autowired private ResElderlyService elderlyService;
    @Autowired private FinTransactionService transactionService;
    @Autowired private NrsCareTaskService careTaskService;
    @Autowired private QlyEvaluationService evaluationService;
    @Autowired private AppApprovalService approvalService;
    @Autowired private DtyIngredientService ingredientService;
    @Autowired private DtySupplierService supplierService;
    @Autowired private DtyProcurementService procurementService;
    @Autowired private com.example.elderlycare.mapper.DtyIngredientMapper ingredientMapper;
    @Autowired private HrAttendanceService attendanceService;
    @Autowired private ResCheckInService checkInService;
    @Autowired private ResCheckOutService checkOutService;

    // ====================== 1. 集团标准库 ======================

    @GetMapping("/standard/care-level/list")
    public BaseResponse<PageResponse<FacCareLevel>> standardCareLevels(@RequestParam(required = false) String levelCode,
                                                                        PageRequest page) {
        QueryWrapper<FacCareLevel> qw = new QueryWrapper<>();
        if (levelCode != null && !levelCode.isEmpty()) qw.eq("level_code", levelCode);
        qw.orderByDesc("level_id");
        return BaseResponse.success(PageResponse.of(careLevelService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/standard/care-level")
    public BaseResponse<Long> saveStandardCareLevel(@RequestBody FacCareLevel entity) {
        careLevelService.save(entity);
        return BaseResponse.success(entity.getLevelId());
    }

    @PutMapping("/standard/care-level/{id}")
    public BaseResponse<Boolean> updateStandardCareLevel(@PathVariable Long id, @RequestBody FacCareLevel entity) {
        entity.setLevelId(id);
        return BaseResponse.success(careLevelService.updateById(entity));
    }

    // ====================== 2. 人员资质管理 ======================

    @GetMapping("/staff/list")
    public BaseResponse<PageResponse<SysUser>> listCenterStaff(@RequestParam(required = false) Long orgId,
                                                                @RequestParam(required = false) String keyword,
                                                                PageRequest page) {
        QueryWrapper<SysUser> qw = new QueryWrapper<>();
        if (orgId != null) qw.eq("org_id", orgId);
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like("real_name", keyword).or().like("phone", keyword));
        }
        qw.orderByDesc("user_id");
        return BaseResponse.success(PageResponse.of(userService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/staff")
    public BaseResponse<Long> saveCenterStaff(@RequestBody SysUser entity) {
        userService.save(entity);
        return BaseResponse.success(entity.getUserId());
    }

    @GetMapping("/staff/qualification-stats")
    public BaseResponse<Map<String, Object>> staffQualificationStats() {
        Map<String, Object> data = new HashMap<>();
        QueryWrapper<SysUser> qw = new QueryWrapper<>();
        qw.select("status, count(*) as cnt");
        qw.groupBy("status");
        data.put("statusStats", userService.listMaps(qw));
        return BaseResponse.success(data);
    }

    // ====================== 3. 统一排班 ======================

    @GetMapping("/attendance/group-by-org")
    public BaseResponse<List<Map<String, Object>>> attendanceGroupByOrg(@RequestParam(required = false) String workMonth) {
        QueryWrapper<HrAttendance> qw = new QueryWrapper<>();
        if (workMonth != null && !workMonth.isEmpty()) qw.likeRight("attendance_date", workMonth);
        qw.select("org_id, count(*) as cnt");
        qw.groupBy("org_id");
        List<Map<String, Object>> rows = attendanceService.listMaps(qw);
        // 补充机构名称
        for (Map<String, Object> row : rows) {
            Object orgId = row.get("org_id");
            if (orgId != null) {
                SysOrganization org = organizationService.getById(Long.valueOf(String.valueOf(orgId)));
                row.put("orgName", org != null ? org.getOrgName() : null);
            }
        }
        return BaseResponse.success(rows);
    }

    // ====================== 4. 供应商管理 ======================

    @GetMapping("/supplier/list")
    public BaseResponse<PageResponse<Map<String, Object>>> listSuppliers(PageRequest page) {
        java.util.List<Map<String, Object>> all = supplierService.listWithIngredientCount();
        long total = all.size();
        int pageNum = page.getPageNum().intValue();
        int pageSize = page.getPageSize().intValue();
        int start = (pageNum - 1) * pageSize;
        int end = (int) Math.min((long) start + pageSize, total);
        java.util.List<Map<String, Object>> records = start < total ? all.subList(start, end) : new java.util.ArrayList<>();

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Map<String, Object>> resultPage =
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        resultPage.setRecords(records);
        resultPage.setTotal(total);
        return BaseResponse.success(PageResponse.of(resultPage));
    }

    @PostMapping("/supplier")
    public BaseResponse<Long> saveSupplier(@RequestBody DtySupplier entity) {
        supplierService.save(entity);
        return BaseResponse.success(entity.getSupplierId());
    }

    @PutMapping("/supplier/{id}")
    public BaseResponse<Boolean> updateSupplier(@PathVariable Long id, @RequestBody DtySupplier entity) {
        entity.setSupplierId(id);
        return BaseResponse.success(supplierService.updateById(entity));
    }

    @DeleteMapping("/supplier/{id}")
    public BaseResponse<Boolean> deleteSupplier(@PathVariable Long id) {
        // 检查是否关联了食材
        long ingredientCount = ingredientMapper.selectCount(
            new QueryWrapper<com.example.elderlycare.entity.DtyIngredient>()
                .eq("default_supplier_id", id));
        if (ingredientCount > 0) {
            throw new RuntimeException("该供应商关联了" + ingredientCount + "个食材，暂不支持删除");
        }
        return BaseResponse.success(supplierService.removeById(id));
    }

    @GetMapping("/procurement/list")
    public BaseResponse<PageResponse<Map<String, Object>>> listProcurements(@RequestParam(required = false) Long orgId,
                                                                        @RequestParam(required = false) String expectedDate,
                                                                        @RequestParam(required = false) String status,
                                                                        PageRequest page) {
        Page<Map<String, Object>> resultPage = procurementService.purchasePage(
            new Page<>(page.getPageNum(), page.getPageSize()), orgId, expectedDate, status);
        return BaseResponse.success(PageResponse.of(resultPage));
    }

    @GetMapping("/procurement/{id}")
    public BaseResponse<Map<String, Object>> getPurchaseDetail(@PathVariable Long id) {
        Map<String, Object> detail = procurementService.getPurchaseDetail(id);
        return BaseResponse.success(detail);
    }

    @PutMapping("/procurement/{id}/ship")
    public BaseResponse<Boolean> shipPurchase(@PathVariable Long id) {
        DtyProcurement entity = new DtyProcurement();
        entity.setProcurementId(id);
        entity.setStatus("PENDING_RECEIVE");
        return BaseResponse.success(procurementService.updateById(entity));
    }

    @PostMapping("/procurement")
    public BaseResponse<Long> saveProcurement(@RequestBody DtyProcurement entity) {
        procurementService.save(entity);
        return BaseResponse.success(entity.getProcurementId());
    }

    @PutMapping("/procurement/{id}/status")
    public BaseResponse<Boolean> updateProcurementStatus(@PathVariable Long id, @RequestParam String status) {
        DtyProcurement entity = new DtyProcurement();
        entity.setProcurementId(id);
        entity.setStatus(status);
        return BaseResponse.success(procurementService.updateById(entity));
    }

    // ====================== 4.5 食材管理 ======================

    @GetMapping("/ingredient/list")
    public BaseResponse<PageResponse<Map<String, Object>>> listIngredients(PageRequest page) {
        String sql = "SELECT " +
                     "i.ingredient_id AS ingredientId, " +
                     "i.ingredient_name AS ingredientName, " +
                     "i.category, " +
                     "i.unit, " +
                     "i.unit_price AS unitPrice, " +
                     "i.default_supplier_id AS defaultSupplierId, " +
                     "i.storage_condition AS storageCondition, " +
                     "i.shelf_life_days AS shelfLifeDays, " +
                     "i.org_id AS orgId, " +
                     "i.status, " +
                     "i.created_at AS createdAt, " +
                     "i.wholesale_price AS wholesalePrice, " +
                     "i.retail_price AS retailPrice, " +
                     "i.purchase_price AS purchasePrice, " +
                     "i.price_updated_at AS priceUpdatedAt, " +
                     "s.supplier_name AS supplierName " +
                     "FROM dty_ingredient i " +
                     "LEFT JOIN dty_supplier s ON s.supplier_id = i.default_supplier_id " +
                     "ORDER BY i.ingredient_id DESC";
        List<Map<String, Object>> all = ingredientMapper.selectListBySql(sql);
        long total = all.size();
        int pageNum = page.getPageNum().intValue();
        int pageSize = page.getPageSize().intValue();
        int start = (pageNum - 1) * pageSize;
        int end = (int) Math.min((long) start + pageSize, total);
        List<Map<String, Object>> records = start < total ? all.subList(start, end) : new ArrayList<>();

        Page<Map<String, Object>> resultPage = new Page<>(pageNum, pageSize);
        resultPage.setRecords(records);
        resultPage.setTotal(total);
        return BaseResponse.success(PageResponse.of(resultPage));
    }

    @PostMapping("/ingredient")
    public BaseResponse<Long> saveIngredient(@RequestBody Map<String, Object> body) {
        DtyIngredient entity = new DtyIngredient();
        entity.setIngredientName((String) body.get("ingredientName"));
        entity.setUnit((String) body.get("unit"));
        if (body.get("defaultSupplierId") != null)
            entity.setDefaultSupplierId(Long.valueOf(body.get("defaultSupplierId").toString()));
        if (body.get("wholesalePrice") != null)
            entity.setWholesalePrice(new BigDecimal(body.get("wholesalePrice").toString()));
        if (body.get("retailPrice") != null)
            entity.setRetailPrice(new BigDecimal(body.get("retailPrice").toString()));
        if (body.get("purchasePrice") != null)
            entity.setPurchasePrice(new BigDecimal(body.get("purchasePrice").toString()));
        // 默认机构ID（中心端管理所有机构，默认设为1）
        if (body.get("orgId") != null)
            entity.setOrgId(Long.valueOf(body.get("orgId").toString()));
        else
            entity.setOrgId(1L);
        entity.setStatus(1);
        ingredientService.save(entity);
        savePriceHistory(entity.getIngredientId(), body, "系统");
        return BaseResponse.success(entity.getIngredientId());
    }

    @PutMapping("/ingredient/{id}")
    public BaseResponse<Boolean> updateIngredient(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        DtyIngredient entity = new DtyIngredient();
        entity.setIngredientId(id);
        entity.setIngredientName((String) body.get("ingredientName"));
        entity.setUnit((String) body.get("unit"));
        if (body.get("defaultSupplierId") != null)
            entity.setDefaultSupplierId(Long.valueOf(body.get("defaultSupplierId").toString()));
        else
            entity.setDefaultSupplierId(null);
        if (body.get("wholesalePrice") != null)
            entity.setWholesalePrice(new BigDecimal(body.get("wholesalePrice").toString()));
        if (body.get("retailPrice") != null)
            entity.setRetailPrice(new BigDecimal(body.get("retailPrice").toString()));
        if (body.get("purchasePrice") != null)
            entity.setPurchasePrice(new BigDecimal(body.get("purchasePrice").toString()));
        boolean ok = ingredientService.updateById(entity);
        return BaseResponse.success(ok);
    }

    @DeleteMapping("/ingredient/{id}")
    public BaseResponse<Boolean> deleteIngredient(@PathVariable Long id) {
        return BaseResponse.success(ingredientService.removeById(id));
    }

    @PutMapping("/ingredient/{id}/price")
    public BaseResponse<Boolean> updateIngredientPrice(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        DtyIngredient entity = new DtyIngredient();
        entity.setIngredientId(id);
        if (body.get("wholesalePrice") != null)
            entity.setWholesalePrice(new BigDecimal(body.get("wholesalePrice").toString()));
        if (body.get("retailPrice") != null)
            entity.setRetailPrice(new BigDecimal(body.get("retailPrice").toString()));
        if (body.get("purchasePrice") != null)
            entity.setPurchasePrice(new BigDecimal(body.get("purchasePrice").toString()));
        entity.setPriceUpdatedAt(java.time.LocalDateTime.now());
        ingredientService.updateById(entity);
        savePriceHistory(id, body, "管理员");
        return BaseResponse.success(true);
    }

    @GetMapping("/ingredient/{id}/detail")
    public BaseResponse<Map<String, Object>> getIngredientDetail(@PathVariable Long id) {
        DtyIngredient ing = ingredientService.getById(id);
        if (ing == null) throw new RuntimeException("食材不存在");
        Map<String, Object> data = new HashMap<>();
        data.put("ingredientId", ing.getIngredientId());
        data.put("ingredientName", ing.getIngredientName());
        data.put("unit", ing.getUnit());
        data.put("wholesalePrice", ing.getWholesalePrice());
        data.put("retailPrice", ing.getRetailPrice());
        data.put("purchasePrice", ing.getPurchasePrice());
        data.put("priceUpdatedAt", ing.getPriceUpdatedAt());
        if (ing.getDefaultSupplierId() != null) {
            DtySupplier sup = supplierService.getById(ing.getDefaultSupplierId());
            data.put("supplierName", sup != null ? sup.getSupplierName() : null);
        }
        return BaseResponse.success(data);
    }

    @GetMapping("/ingredient/{id}/price-history")
    public BaseResponse<List<Map<String, Object>>> getIngredientPriceHistory(@PathVariable Long id) {
        String sql = "SELECT " +
                     "price_id AS priceId, " +
                     "ingredient_id AS ingredientId, " +
                     "wholesale_price AS wholesalePrice, " +
                     "retail_price AS retailPrice, " +
                     "purchase_price AS purchasePrice, " +
                     "updated_by AS updatedBy, " +
                     "updated_at AS updatedAt " +
                     "FROM dty_ingredient_price WHERE ingredient_id = " + id + " ORDER BY updated_at ASC";
        List<Map<String, Object>> list = ingredientMapper.selectListBySql(sql);
        return BaseResponse.success(list);
    }

    private void savePriceHistory(Long ingredientId, Map<String, Object> body, String updater) {
        try {
            String sql = "INSERT INTO dty_ingredient_price (ingredient_id, wholesale_price, retail_price, purchase_price, updated_by, updated_at) VALUES (" +
                ingredientId + ", " +
                (body.get("wholesalePrice") != null ? body.get("wholesalePrice") : "NULL") + ", " +
                (body.get("retailPrice") != null ? body.get("retailPrice") : "NULL") + ", " +
                (body.get("purchasePrice") != null ? body.get("purchasePrice") : "NULL") + ", " +
                "'" + updater + "', NOW())";
            ingredientMapper.executeSql(sql);
        } catch (Exception e) { /* ignore */ }
    }

    // ====================== 5. 集团报表 ======================

    @GetMapping("/report/org-occupancy")
    public BaseResponse<List<Map<String, Object>>> orgOccupancyReport() {
        List<SysOrganization> orgs = organizationService.list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysOrganization org : orgs) {
            Map<String, Object> item = new HashMap<>();
            item.put("orgId", org.getOrgId());
            item.put("orgName", org.getOrgName());

            QueryWrapper<FacBed> bedQw = new QueryWrapper<>();
            bedQw.eq("org_id", org.getOrgId());
            item.put("totalBeds", bedService.count(bedQw));
            bedQw.eq("status", "OCCUPIED");
            item.put("occupiedBeds", bedService.count(bedQw));

            item.put("elderlyCount", elderlyService.count(new QueryWrapper<ResElderly>().eq("org_id", org.getOrgId())));

            QueryWrapper<FinTransaction> finQw = new QueryWrapper<>();
            finQw.eq("org_id", org.getOrgId());
            finQw.select("sum(amount) as total");
            Map<String, Object> amount = transactionService.getMap(finQw);
            item.put("totalAmount", amount == null ? BigDecimal.ZERO : amount.get("total"));

            result.add(item);
        }
        return BaseResponse.success(result);
    }

    @GetMapping("/report/quality-compare")
    public BaseResponse<Map<String, Object>> qualityCompare() {
        Map<String, Object> data = new HashMap<>();
        QueryWrapper<QlyEvaluation> qw = new QueryWrapper<>();
        qw.select("org_id, avg(eval_score) as avg_score, count(*) as cnt");
        qw.groupBy("org_id");
        data.put("evaluationAvg", evaluationService.listMaps(qw));

        QueryWrapper<NrsCareTask> taskQw = new QueryWrapper<>();
        taskQw.select("count(*) as cnt");
        taskQw.eq("task_status", "DONE");
        data.put("taskDoneCount", careTaskService.getMap(taskQw));
        return BaseResponse.success(data);
    }

    // ====================== 6. 质量督导 ======================

    @GetMapping("/inspection/list")
    public BaseResponse<PageResponse<QlyEvaluation>> listInspections(@RequestParam(required = false) Long orgId,
                                                                      PageRequest page) {
        QueryWrapper<QlyEvaluation> qw = new QueryWrapper<>();
        if (orgId != null) qw.eq("org_id", orgId);
        qw.orderByDesc("eval_date");
        return BaseResponse.success(PageResponse.of(evaluationService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @GetMapping("/inspection/rectification")
    public BaseResponse<PageResponse<AppApproval>> listRectification(@RequestParam(required = false) Long orgId,
                                                                      @RequestParam(required = false) String status,
                                                                      PageRequest page) {
        QueryWrapper<AppApproval> qw = new QueryWrapper<>();
        if (orgId != null) qw.eq("org_id", orgId);
        qw.eq("approval_type", "RECTIFICATION");
        if (status != null && !status.isEmpty()) qw.eq("status", status);
        qw.orderByDesc("approval_id");
        return BaseResponse.success(PageResponse.of(approvalService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }
}
