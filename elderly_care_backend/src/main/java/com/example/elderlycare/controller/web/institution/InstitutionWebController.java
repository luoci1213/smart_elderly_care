package com.example.elderlycare.controller.web.institution;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.elderlycare.dto.request.PageRequest;
import com.example.elderlycare.dto.response.BaseResponse;
import com.example.elderlycare.dto.response.PageResponse;
import com.example.elderlycare.entity.*;
import com.example.elderlycare.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 机构端（WEB）— 单店核心后台接口
 */
@RestController
@RequestMapping("/web/institution")
public class InstitutionWebController {

    @Autowired private ResElderlyService elderlyService;
    @Autowired private ResHealthRecordService healthRecordService;
    @Autowired private ResFamilyContactService familyContactService;
    @Autowired private ResCheckInService checkInService;
    @Autowired private ResCheckOutService checkOutService;
    @Autowired private FacBedService bedService;
    @Autowired private FacCareLevelService careLevelService;
    @Autowired private NrsCareTaskService careTaskService;
    @Autowired private NrsBedTransferService bedTransferService;
    @Autowired private MedMedicationService medicationService;
    @Autowired private MedWardRoundService wardRoundService;
    @Autowired private NrsOutingService outingService;
    @Autowired private DtyMealRecordService mealRecordService;
    @Autowired private DtyIngredientService ingredientService;
    @Autowired private DtySupplierService supplierService;
    @Autowired private FinTransactionService transactionService;
    @Autowired private HrAttendanceService attendanceService;
    @Autowired private HrSalaryService salaryService;
    @Autowired private SysUserService userService;
    @Autowired private AppApprovalService approvalService;
    @Autowired private ActActivityService activityService;
    @Autowired private QlyEvaluationService evaluationService;
    @Autowired private NrsNightPatrolService nightPatrolService;
    @Autowired private ElderScheduleService elderScheduleService;
    @Autowired private ElderCarePlanService elderCarePlanService;
    @Autowired private ResBookingService resBookingService;
    @Autowired private CareLevelChangeService careLevelChangeService;
    @Autowired private PartnerOrgService partnerOrgService;
    @Autowired private AdminInspectionService adminInspectionService;
    @Autowired private DebtCollectionService debtCollectionService;
    @Autowired private AdmissionFeeService admissionFeeService;
    @Autowired private DischargeSettlementService dischargeSettlementService;
    @Autowired private SalaryWelfareService salaryWelfareService;
    @Autowired private DepartmentService departmentService;
    @Autowired private PostService postService;
    @Autowired private CaregiverSalaryService caregiverSalaryService;
    @Autowired private TaskRewardService taskRewardService;
    @Autowired private ResElderFileService elderFileService;
    @Autowired private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    private List<Long> getElderlyIdsByOrg(Long orgId) {
        QueryWrapper<ResElderly> qw = new QueryWrapper<>();
        qw.eq("org_id", orgId);
        qw.select("elderly_id");
        return elderlyService.listObjs(qw, obj -> ((Number) obj).longValue());
    }

    // ====================== 1. 老人档案管理 ======================

    @GetMapping("/elderly/list")
    public BaseResponse<?> listElderly(
            @RequestParam(defaultValue = "0") Integer orgId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "50") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT e.elderly_id AS elderlyId, e.elderly_name AS elderlyName, " +
                "e.gender, e.id_card AS idCard, e.age, e.bed_id AS bedId, " +
                "e.caregiver_name AS caregiverName, " +
                "e.check_in_status AS checkInStatus, e.status, " +
                "e.profile_photo AS avatar, " +
                "fb.bed_no AS bedNo, fb.floor_no AS floorNo " +
                "FROM res_elderly e " +
                "LEFT JOIN fac_bed fb ON e.bed_id = fb.bed_id " +
                "WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (orgId != null && orgId > 0) { sql.append(" AND e.org_id = ?"); params.add(orgId); }
            if (keyword != null && !keyword.isEmpty()) {
                sql.append(" AND (e.elderly_name LIKE ? OR e.id_card LIKE ?)");
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
            }
            if (status != null) { sql.append(" AND e.status = ?"); params.add(status); }

            String countSql = "SELECT COUNT(*) FROM (" + sql + ") t";
            long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

            sql.append(" ORDER BY e.elderly_id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/elderly/{elderlyId}")
    public BaseResponse<Map<String, Object>> getElderlyDetail(@PathVariable Long elderlyId) {
        Map<String, Object> data = new HashMap<>();
        data.put("elderly", elderlyService.getById(elderlyId));
        data.put("healthRecords", healthRecordService.list(new QueryWrapper<ResHealthRecord>().eq("elderly_id", elderlyId)));
        data.put("contacts", familyContactService.list(new QueryWrapper<ResFamilyContact>().eq("elderly_id", elderlyId)));
        return BaseResponse.success(data);
    }

    @PostMapping("/elderly")
    public BaseResponse<Long> saveElderly(@RequestBody ResElderly entity) {
        elderlyService.save(entity);
        return BaseResponse.success(entity.getElderlyId());
    }

    @PutMapping("/elderly/{elderlyId}")
    public BaseResponse<Boolean> updateElderly(@PathVariable Long elderlyId, @RequestBody ResElderly entity) {
        entity.setElderlyId(elderlyId);
        return BaseResponse.success(elderlyService.updateById(entity));
    }

    @DeleteMapping("/elderly/{elderlyId}")
    public BaseResponse<Boolean> deleteElderly(@PathVariable Long elderlyId) {
        return BaseResponse.success(elderlyService.removeById(elderlyId));
    }

    @PutMapping("/elderly/{elderlyId}/caregiver")
    public BaseResponse<?> assignCaregiver(@PathVariable Long elderlyId, @RequestBody Map<String, Object> body) {
        try {
            String caregiverName = toStr(body.get("caregiverName"));
            jdbcTemplate.update("UPDATE res_elderly SET caregiver_name = ? WHERE elderly_id = ?", caregiverName, elderlyId);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "分配失败: " + e.getMessage());
        }
    }

    // ====================== 2. 入住/退住管理 ======================

    @GetMapping("/check-in/list")
    public BaseResponse<PageResponse<ResCheckIn>> listCheckIn(@RequestParam Long orgId,
                                                               @RequestParam(required = false) String checkInType,
                                                               PageRequest page) {
        QueryWrapper<ResCheckIn> qw = new QueryWrapper<>();
        qw.eq("org_id", orgId);
        if (checkInType != null && !checkInType.isEmpty()) qw.eq("check_in_type", checkInType);
        qw.orderByDesc("created_at");
        return BaseResponse.success(PageResponse.of(checkInService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/check-in")
    public BaseResponse<Long> saveCheckIn(@RequestBody ResCheckIn entity) {
        checkInService.save(entity);
        return BaseResponse.success(entity.getCheckInId());
    }

    @GetMapping("/check-out/list")
    public BaseResponse<PageResponse<ResCheckOut>> listCheckOut(@RequestParam Long orgId, PageRequest page) {
        QueryWrapper<ResCheckOut> qw = new QueryWrapper<>();
        qw.eq("org_id", orgId);
        qw.orderByDesc("created_at");
        return BaseResponse.success(PageResponse.of(checkOutService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    // ====================== 3. 床位与房间管理 ======================

    @GetMapping("/bed/list")
    public BaseResponse<Map<String, Object>> listBeds(@RequestParam(defaultValue = "1") Integer pageNum,
                                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                                      @RequestParam(required = false) String roomNo,
                                                      @RequestParam(required = false) String status) {
        try {
            // 确保表和列存在
            try { jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS fac_bed (" +
                "bed_id INT AUTO_INCREMENT PRIMARY KEY," +
                "bed_no VARCHAR(20) NOT NULL COMMENT '床位号'," +
                "room_no VARCHAR(20) COMMENT '房间号'," +
                "floor_no VARCHAR(20) COMMENT '楼层号'," +
                "monthly_rate DECIMAL(10,2) DEFAULT 0 COMMENT '月价格'," +
                "status VARCHAR(20) DEFAULT 'AVAILABLE' COMMENT '状态'," +
                "current_elderly_id INT COMMENT '当前入住老人ID'," +
                "creator_name VARCHAR(50) COMMENT '创建人'," +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"); } catch (Exception ignore) {}
            ensureColumn("fac_bed", "creator_name", "VARCHAR(50) COMMENT '创建人'");
            ensureColumn("fac_bed", "monthly_rate", "DECIMAL(10,2) DEFAULT 0");

            StringBuilder where = new StringBuilder(" WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (roomNo != null && !roomNo.isEmpty()) {
                where.append(" AND b.room_no COLLATE utf8mb4_general_ci = ?");
                params.add(roomNo);
            }
            if (status != null && !status.isEmpty()) {
                where.append(" AND b.status = ?");
                params.add(status);
            }

            String countSql = "SELECT COUNT(*) FROM fac_bed b" + where;
            int total = jdbcTemplate.queryForObject(countSql, Integer.class, params.toArray());

            String dataSql =
                "SELECT b.bed_id AS bedId, b.bed_no AS bedNo, b.room_no AS roomNo, b.floor_no AS floorNo, " +
                "b.monthly_rate AS monthlyRate, b.status, b.current_elderly_id AS currentElderlyId, " +
                "b.creator_name AS creatorName, " +
                "DATE_FORMAT(b.created_at, '%Y-%m-%d %H:%i') AS createdAt, " +
                "e.elderly_name AS elderlyName, e.gender AS elderlyGender, e.id_card AS idCard " +
                "FROM fac_bed b " +
                "LEFT JOIN res_elderly e ON b.current_elderly_id = e.elderly_id " +
                where + " ORDER BY b.room_no, b.bed_no LIMIT ? OFFSET ?";
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, params.toArray());

            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("records", records);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/bed/room-tree")
    public BaseResponse<List<Map<String, Object>>> bedRoomTree() {
        try {
            String sql =
                "SELECT f.floor_no AS floorNo, r.room_id AS roomId, r.room_no AS roomNo, " +
                "(SELECT COUNT(*) FROM fac_bed b WHERE b.room_no COLLATE utf8mb4_general_ci = r.room_no) AS bedCount " +
                "FROM fac_floor f " +
                "LEFT JOIN fac_room r ON r.floor_no COLLATE utf8mb4_general_ci = f.floor_no " +
                "ORDER BY f.floor_no, r.room_no";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "获取房间树失败: " + e.getMessage());
        }
    }

    @PostMapping("/bed")
    public BaseResponse<Long> saveBed(@RequestBody Map<String, Object> body) {
        try {
            String bedNo = body.get("bedNo") != null ? body.get("bedNo").toString().trim() : "";
            String roomNo = body.get("roomNo") != null ? body.get("roomNo").toString().trim() : "";
            BigDecimal monthlyRate = body.get("monthlyRate") != null ?
                new BigDecimal(body.get("monthlyRate").toString()) : new BigDecimal("0");
            String creatorName = body.get("creatorName") != null ? body.get("creatorName").toString() : "";

            if (bedNo.isEmpty()) return BaseResponse.error(400, "床位号不能为空");
            if (roomNo.isEmpty()) return BaseResponse.error(400, "请选择房间");

            // 获取楼层号
            final String[] floorNoArr = { "" };
            try {
                String fn = jdbcTemplate.queryForObject(
                    "SELECT floor_no FROM fac_room WHERE room_no COLLATE utf8mb4_general_ci = ? LIMIT 1",
                    String.class, roomNo);
                floorNoArr[0] = fn != null ? fn : "";
            } catch (Exception e) {
                floorNoArr[0] = "";
            }

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(conn -> {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO fac_bed (bed_no, room_no, floor_no, monthly_rate, status, creator_name, org_id) VALUES (?, ?, ?, ?, 'AVAILABLE', ?, 1)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, bedNo);
                ps.setString(2, roomNo);
                ps.setString(3, floorNoArr[0]);
                ps.setBigDecimal(4, monthlyRate);
                ps.setString(5, creatorName);
                return ps;
            }, keyHolder);
            return BaseResponse.success(keyHolder.getKey().longValue());
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @PutMapping("/bed/{id}")
    public BaseResponse<Boolean> updateBed(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String bedNo = body.get("bedNo") != null ? body.get("bedNo").toString().trim() : "";
            String roomNo = body.get("roomNo") != null ? body.get("roomNo").toString().trim() : "";
            BigDecimal monthlyRate = body.get("monthlyRate") != null ?
                new BigDecimal(body.get("monthlyRate").toString()) : null;
            String status = body.get("status") != null ? body.get("status").toString() : null;

            if (bedNo.isEmpty()) return BaseResponse.error(400, "床位号不能为空");

            String floorNo = "";
            if (roomNo != null && !roomNo.isEmpty()) {
                try {
                    floorNo = jdbcTemplate.queryForObject(
                        "SELECT floor_no FROM fac_room WHERE room_no COLLATE utf8mb4_general_ci = ? LIMIT 1",
                        String.class, roomNo);
                } catch (Exception ignore) {}
            }

            List<Object> params = new ArrayList<>();
            StringBuilder sql = new StringBuilder("UPDATE fac_bed SET bed_no=?, room_no=?, floor_no=?");
            params.add(bedNo);
            params.add(roomNo);
            params.add(floorNo);
            if (monthlyRate != null) { sql.append(", monthly_rate=?"); params.add(monthlyRate); }
            if (status != null) { sql.append(", status=?"); params.add(status); }
            sql.append(" WHERE bed_id=?");
            params.add(id);

            jdbcTemplate.update(sql.toString(), params.toArray());
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/bed/{id}")
    public BaseResponse<Boolean> deleteBed(@PathVariable Long id) {
        try {
            // 检查是否有关联老人
            Integer elderlyId = null;
            try {
                elderlyId = jdbcTemplate.queryForObject(
                    "SELECT current_elderly_id FROM fac_bed WHERE bed_id = ?", Integer.class, id);
            } catch (Exception ignore) {}
            if (elderlyId != null && elderlyId > 0) {
                return BaseResponse.error(400, "该床位关联了老人，暂不支持删除操作");
            }
            jdbcTemplate.update("DELETE FROM fac_bed WHERE bed_id = ?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    @PutMapping("/bed/checkin")
    public BaseResponse<Boolean> checkInBed(@RequestBody Map<String, Object> body) {
        try {
            Integer bedId = toInt(body.get("bedId"));
            Integer elderlyId = toInt(body.get("elderlyId"));
            if (bedId == null || elderlyId == null) return BaseResponse.error(400, "参数不完整");
            jdbcTemplate.update("UPDATE fac_bed SET current_elderly_id = ?, status = 'OCCUPIED' WHERE bed_id = ?", elderlyId, bedId);
            try { jdbcTemplate.update("UPDATE res_elderly SET bed_id = ? WHERE elderly_id = ?", bedId, elderlyId); } catch (Exception e2) { e2.printStackTrace(); }
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "入住失败: " + e.getMessage());
        }
    }

    // ====================== 3.3 审批设置 =======================

    @PostMapping("/approval-flow")
    public BaseResponse<Long> saveApprovalFlow(@RequestBody Map<String, Object> body) {
        try {
            ensureTable("sys_approval_flow", "flow_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "flow_name VARCHAR(100) NOT NULL COMMENT '审批流名称', " +
                "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP");
            String flowName = toStr(body.get("flowName"));
            if (flowName.isEmpty()) return BaseResponse.error(400, "审批流名称不能为空");
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(conn -> {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO sys_approval_flow (flow_name) VALUES (?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, flowName);
                return ps;
            }, keyHolder);
            return BaseResponse.success(keyHolder.getKey().longValue());
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @GetMapping("/approval-flow/list")
    public BaseResponse<Map<String, Object>> listApprovalFlows(@RequestParam(defaultValue = "1") Integer pageNum,
                                                                @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            ensureTable("sys_approval_flow", "flow_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "flow_name VARCHAR(100) NOT NULL COMMENT '审批流名称', " +
                "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP");

            String countSql = "SELECT COUNT(*) FROM sys_approval_flow";
            int total = jdbcTemplate.queryForObject(countSql, Integer.class);

            String dataSql = "SELECT f.flow_id AS flowId, f.flow_name AS flowName, " +
                "DATE_FORMAT(f.updated_at, '%Y-%m-%d %H:%i') AS updatedAt, " +
                "(SELECT COUNT(*) FROM sys_approval_node n WHERE n.flow_id = f.flow_id) AS nodeCount " +
                "FROM sys_approval_flow f ORDER BY f.flow_id LIMIT ? OFFSET ?";
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, pageSize, (pageNum - 1) * pageSize);

            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("records", records);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/approval-node/list")
    public BaseResponse<Map<String, Object>> listApprovalNodes(@RequestParam Long flowId,
                                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            ensureTable("sys_approval_node", "node_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "flow_id INT NOT NULL, sort_order INT DEFAULT 0, " +
                "staff_name VARCHAR(50), phone VARCHAR(20), dept VARCHAR(50), role VARCHAR(50), avatar VARCHAR(255)");

            String countSql = "SELECT COUNT(*) FROM sys_approval_node WHERE flow_id = ?";
            int total = jdbcTemplate.queryForObject(countSql, Integer.class, flowId);

            String dataSql = "SELECT n.node_id AS nodeId, n.sort_order AS sortOrder, " +
                "n.staff_name AS staffName, n.phone AS phone, n.dept AS dept, " +
                "n.role AS role, n.avatar AS avatar " +
                "FROM sys_approval_node n WHERE n.flow_id = ? ORDER BY n.sort_order LIMIT ? OFFSET ?";
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, flowId, pageSize, (pageNum - 1) * pageSize);

            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("records", records);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/approval-node")
    public BaseResponse<Long> saveApprovalNode(@RequestBody Map<String, Object> body) {
        try {
            ensureTable("sys_approval_node", "node_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "flow_id INT NOT NULL, sort_order INT DEFAULT 0, " +
                "staff_name VARCHAR(50), phone VARCHAR(20), dept VARCHAR(50), role VARCHAR(50), avatar VARCHAR(255)");

            Integer flowId = toInt(body.get("flowId"));
            String staffName = toStr(body.get("staffName"));
            String phone = toStr(body.get("phone"));
            String dept = toStr(body.get("dept"));
            String role = toStr(body.get("role"));
            String avatar = toStr(body.get("avatar"));

            if (flowId == null || staffName.isEmpty()) return BaseResponse.error(400, "参数不完整");

            final int[] maxOrderArr = {0};
            try { maxOrderArr[0] = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(sort_order),0) FROM sys_approval_node WHERE flow_id = ?", Integer.class, flowId); } catch (Exception ignore) {}

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(conn -> {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO sys_approval_node (flow_id, sort_order, staff_name, phone, dept, role, avatar) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, flowId);
                ps.setInt(2, maxOrderArr[0] + 1);
                ps.setString(3, staffName);
                ps.setString(4, phone);
                ps.setString(5, dept);
                ps.setString(6, role);
                ps.setString(7, avatar);
                return ps;
            }, keyHolder);
            return BaseResponse.success(keyHolder.getKey().longValue());
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/approval-node/{id}")
    public BaseResponse<Boolean> deleteApprovalNode(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM sys_approval_node WHERE node_id = ?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    @PutMapping("/approval-node/move")
    public BaseResponse<Boolean> moveApprovalNode(@RequestBody Map<String, Object> body) {
        try {
            Integer nodeId = toInt(body.get("nodeId"));
            String direction = toStr(body.get("direction")); // up or down
            if (nodeId == null) return BaseResponse.error(400, "参数不完整");

            Map<String, Object> current = jdbcTemplate.queryForMap(
                "SELECT node_id, flow_id, sort_order FROM sys_approval_node WHERE node_id = ?", nodeId);
            int currentOrder = ((Number) current.get("sort_order")).intValue();
            int flowId = ((Number) current.get("flow_id")).intValue();

            int targetOrder = "up".equals(direction) ? currentOrder - 1 : currentOrder + 1;
            Map<String, Object> sibling = null;
            try { sibling = jdbcTemplate.queryForMap(
                "SELECT node_id, sort_order FROM sys_approval_node WHERE flow_id = ? AND sort_order = ?",
                flowId, targetOrder); } catch (Exception ignore) {}

            if (sibling != null) {
                int siblingId = ((Number) sibling.get("node_id")).intValue();
                jdbcTemplate.update("UPDATE sys_approval_node SET sort_order = ? WHERE node_id = ?", currentOrder, siblingId);
                jdbcTemplate.update("UPDATE sys_approval_node SET sort_order = ? WHERE node_id = ?", targetOrder, nodeId);
            }
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    @GetMapping("/staff/select-list")
    public BaseResponse<Map<String, Object>> listStaffForSelect(@RequestParam(defaultValue = "1") Integer pageNum,
                                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                                       @RequestParam(required = false) String keyword,
                                                       @RequestParam(required = false) String dept) {
        try {
            ensureTable("sys_staff", "staff_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "staff_name VARCHAR(50) NOT NULL, phone VARCHAR(20), dept VARCHAR(50), " +
                "position VARCHAR(50), gender VARCHAR(10), avatar VARCHAR(255)");

            StringBuilder where = new StringBuilder(" WHERE 1=1 ");
            List<Object> params = new ArrayList<>();
            if (keyword != null && !keyword.isEmpty()) { where.append(" AND s.staff_name LIKE ?"); params.add("%" + keyword + "%"); }
            if (dept != null && !dept.isEmpty()) { where.append(" AND s.dept = ?"); params.add(dept); }

            String countSql = "SELECT COUNT(*) FROM sys_staff s" + where;
            int total = jdbcTemplate.queryForObject(countSql, Integer.class, params.toArray());

            String dataSql = "SELECT s.staff_id AS staffId, s.staff_name AS staffName, s.phone AS phone, " +
                "s.dept AS dept, s.position AS position, s.gender AS gender, s.avatar AS avatar " +
                "FROM sys_staff s" + where.toString() + " ORDER BY s.staff_id LIMIT ? OFFSET ?";
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, params.toArray());

            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("records", records);

            // 去重部门列表
            List<String> depts = jdbcTemplate.queryForList("SELECT DISTINCT dept FROM sys_staff WHERE dept IS NOT NULL AND dept != '' ORDER BY dept", String.class);
            result.put("depts", depts);

            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/staff/save")
    public BaseResponse<Long> saveStaff(@RequestBody Map<String, Object> body) {
        try {
            ensureTable("sys_staff", "staff_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "staff_name VARCHAR(50) NOT NULL, phone VARCHAR(20), dept VARCHAR(50), " +
                "position VARCHAR(50), gender VARCHAR(10), avatar VARCHAR(255)");
            String staffName = toStr(body.get("staffName"));
            String phone = toStr(body.get("phone"));
            String dept = toStr(body.get("dept"));
            String position = toStr(body.get("position"));
            String gender = toStr(body.get("gender"));
            if (staffName.isEmpty()) return BaseResponse.error(400, "姓名不能为空");
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(conn -> {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO sys_staff (staff_name, phone, dept, position, gender) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, staffName);
                ps.setString(2, phone);
                ps.setString(3, dept);
                ps.setString(4, position);
                ps.setString(5, gender);
                return ps;
            }, keyHolder);
            return BaseResponse.success(keyHolder.getKey().longValue());
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @GetMapping("/bed/status-stats")
    public BaseResponse<Map<String, Long>> bedStatusStats(@RequestParam Long orgId) {
        QueryWrapper<FacBed> qw = new QueryWrapper<>();
        qw.eq("org_id", orgId);
        qw.select("status, count(*) as cnt");
        qw.groupBy("status");
        Map<String, Long> map = new HashMap<>();
        for (Map<String, Object> row : bedService.listMaps(qw)) {
            map.put(String.valueOf(row.get("status")), ((Number) row.get("cnt")).longValue());
        }
        return BaseResponse.success(map);
    }

    // ====================== 3.1 楼层管理 ======================

    @GetMapping("/floor/list")
    public BaseResponse<Map<String, Object>> listFloors(@RequestParam(defaultValue = "1") Integer pageNum,
                                                         @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            // 确保表存在
            try {
                jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS fac_floor (" +
                    "floor_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "floor_no VARCHAR(20) NOT NULL COMMENT '楼层号'," +
                    "creator_name VARCHAR(50) COMMENT '创建人'," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                    "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
                jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS fac_room (" +
                    "room_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "room_no VARCHAR(20) NOT NULL COMMENT '房间号'," +
                    "floor_no VARCHAR(20) NOT NULL COMMENT '所属楼层'," +
                    "room_type VARCHAR(30) COMMENT '房间类型'," +
                    "status VARCHAR(20) DEFAULT 'AVAILABLE' COMMENT '状态'," +
                    "org_id INT COMMENT '机构ID'," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            } catch (Exception ignore) {}

            String countSql = "SELECT COUNT(*) FROM fac_floor";
            int total = jdbcTemplate.queryForObject(countSql, Integer.class);

            String dataSql = "SELECT f.floor_id AS floorId, f.floor_no AS floorNo, f.creator_name AS creatorName, " +
                "DATE_FORMAT(f.created_at, '%Y-%m-%d %H:%i') AS createdAt, " +
                "(SELECT COUNT(*) FROM fac_room r WHERE r.floor_no COLLATE utf8mb4_unicode_ci = f.floor_no COLLATE utf8mb4_unicode_ci) AS roomCount " +
                "FROM fac_floor f ORDER BY f.floor_id LIMIT ? OFFSET ?";
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, pageSize, (pageNum - 1) * pageSize);

            Map<String, Object> result = new HashMap<>();
            result.put("records", records);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/floor")
    public BaseResponse<Long> saveFloor(@RequestBody Map<String, Object> body) {
        try {
            String floorNo = body.get("floorNo") != null ? body.get("floorNo").toString().trim() : "";
            if (floorNo.isEmpty()) return BaseResponse.error(400, "楼层号不能为空");
            String creatorName = body.get("creatorName") != null ? body.get("creatorName").toString() : "";

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(conn -> {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO fac_floor (floor_no, creator_name, created_at) VALUES (?, ?, NOW())",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, floorNo);
                ps.setString(2, creatorName);
                return ps;
            }, keyHolder);
            return BaseResponse.success(keyHolder.getKey().longValue());
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @PutMapping("/floor/{id}")
    public BaseResponse<Boolean> updateFloor(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        try {
            String floorNo = body.get("floorNo") != null ? body.get("floorNo").toString().trim() : "";
            if (floorNo.isEmpty()) return BaseResponse.error(400, "楼层号不能为空");
            jdbcTemplate.update("UPDATE fac_floor SET floor_no = ?, updated_at = NOW() WHERE floor_id = ?", floorNo, id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/floor/{id}")
    public BaseResponse<Map<String, Object>> deleteFloor(@PathVariable Integer id) {
        try {
            // 检查是否关联房间
            Map<String, Object> floor = jdbcTemplate.queryForMap("SELECT floor_no FROM fac_floor WHERE floor_id = ?", id);
            String floorNo = floor.get("floor_no").toString();

            int roomCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM fac_room WHERE floor_no = ?", Integer.class, floorNo);

            Map<String, Object> result = new HashMap<>();
            if (roomCount > 0) {
                result.put("canDelete", false);
                result.put("message", "该楼层关联了若干房间");
                return BaseResponse.success(result);
            }
            jdbcTemplate.update("DELETE FROM fac_floor WHERE floor_id = ?", id);
            result.put("canDelete", true);
            result.put("message", "删除成功");
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    @PostMapping("/room")
    public BaseResponse<Long> saveRoom(@RequestBody Map<String, Object> body) {
        try {
            // 确保表结构完整（MySQL兼容：逐列尝试添加，忽略"重复列"错误）
            ensureColumn("fac_room", "room_type", "VARCHAR(30) COMMENT '房间类型'");
            ensureColumn("fac_room", "bed_count", "INT DEFAULT 0 COMMENT '床位数'");
            ensureColumn("fac_room", "creator_name", "VARCHAR(50) COMMENT '创建人'");
            ensureColumn("fac_room", "image_url", "VARCHAR(255) COMMENT '房间图片'");

            String roomNo = body.get("roomNo") != null ? body.get("roomNo").toString().trim() : "";
            String floorNo = body.get("floorNo") != null ? body.get("floorNo").toString().trim() : "";
            String roomType = body.get("roomType") != null ? body.get("roomType").toString() : "";
            Integer bedCount = toInt(body.get("bedCount"));
            String creatorName = body.get("creatorName") != null ? body.get("creatorName").toString() : "";

            if (roomNo.isEmpty()) return BaseResponse.error(400, "房间号不能为空");
            if (floorNo.isEmpty()) return BaseResponse.error(400, "请选择所属楼层");

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(conn -> {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO fac_room (room_no, floor_no, room_type, bed_count, creator_name, created_at) VALUES (?, ?, ?, ?, ?, NOW())",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, roomNo);
                ps.setString(2, floorNo);
                ps.setString(3, roomType);
                ps.setInt(4, bedCount != null ? bedCount : 0);
                ps.setString(5, creatorName);
                return ps;
            }, keyHolder);
            return BaseResponse.success(keyHolder.getKey().longValue());
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @GetMapping("/room/list")
    public BaseResponse<Map<String, Object>> listRooms(@RequestParam(defaultValue = "1") Integer pageNum,
                                                       @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            // 确保列存在
            ensureColumn("fac_room", "room_type", "VARCHAR(30)");
            ensureColumn("fac_room", "bed_count", "INT DEFAULT 0");
            ensureColumn("fac_room", "creator_name", "VARCHAR(50)");
            ensureColumn("fac_room", "image_url", "VARCHAR(255)");

            String countSql = "SELECT COUNT(*) FROM fac_room";
            int total = jdbcTemplate.queryForObject(countSql, Integer.class);

            String dataSql =
                "SELECT r.room_id AS roomId, r.room_no AS roomNo, r.floor_no AS floorNo, " +
                "r.room_type AS roomType, r.bed_count AS bedCount, " +
                "r.creator_name AS creatorName, " +
                "DATE_FORMAT(r.created_at, '%Y-%m-%d %H:%i') AS createdAt, " +
                "(SELECT COUNT(*) FROM fac_bed b WHERE b.room_no COLLATE utf8mb4_unicode_ci = r.room_no COLLATE utf8mb4_unicode_ci AND b.status = 'OCCUPIED') AS occupiedBeds, " +
                "(SELECT GROUP_CONCAT(e.elderly_name SEPARATOR '、') FROM fac_bed b " +
                " LEFT JOIN res_elderly e ON b.current_elderly_id = e.elderly_id " +
                " WHERE b.room_no COLLATE utf8mb4_unicode_ci = r.room_no COLLATE utf8mb4_unicode_ci AND b.status = 'OCCUPIED' AND e.elderly_name IS NOT NULL) AS elderlyNames " +
                "FROM fac_room r ORDER BY r.room_id LIMIT ? OFFSET ?";
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, pageSize, (pageNum - 1) * pageSize);

            Map<String, Object> result = new HashMap<>();
            result.put("records", records);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PutMapping("/room/{id}")
    public BaseResponse<Boolean> updateRoom(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        try {
            String roomNo = body.get("roomNo") != null ? body.get("roomNo").toString().trim() : "";
            String floorNo = body.get("floorNo") != null ? body.get("floorNo").toString().trim() : "";
            String roomType = body.get("roomType") != null ? body.get("roomType").toString() : "";
            Integer bedCount = toInt(body.get("bedCount"));
            if (roomNo.isEmpty()) return BaseResponse.error(400, "房间号不能为空");
            jdbcTemplate.update(
                "UPDATE fac_room SET room_no=?, floor_no=?, room_type=?, bed_count=?, updated_at=NOW() WHERE room_id=?",
                roomNo, floorNo, roomType, bedCount != null ? bedCount : 0, id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/room/{id}")
    public BaseResponse<Map<String, Object>> deleteRoom(@PathVariable Integer id) {
        try {
            Map<String, Object> room = jdbcTemplate.queryForMap("SELECT room_no FROM fac_room WHERE room_id = ?", id);
            String roomNo = room.get("room_no").toString();

            int bedCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM fac_bed WHERE room_no COLLATE utf8mb4_unicode_ci = ? COLLATE utf8mb4_unicode_ci", Integer.class, roomNo);

            Map<String, Object> result = new HashMap<>();
            if (bedCount > 0) {
                result.put("canDelete", false);
                result.put("message", "该房间关联了若干床位");
                return BaseResponse.success(result);
            }
            jdbcTemplate.update("DELETE FROM fac_room WHERE room_id = ?", id);
            result.put("canDelete", true);
            result.put("message", "删除成功");
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    @GetMapping("/care-level/list")
    public BaseResponse<List<FacCareLevel>> listCareLevels(@RequestParam Long orgId) {
        return BaseResponse.success(careLevelService.list(new QueryWrapper<FacCareLevel>().eq("org_id", orgId).orderByDesc("level_id")));
    }

    // ====================== 4. 护理管理 ======================

    @GetMapping("/care-task/list")
    public BaseResponse<PageResponse<NrsCareTask>> listCareTasks(@RequestParam Long orgId,
                                                                  @RequestParam(required = false) String taskStatus,
                                                                  @RequestParam(required = false) Long assigneeId,
                                                                  PageRequest page) {
        List<Long> elderlyIds = getElderlyIdsByOrg(orgId);
        if (elderlyIds.isEmpty()) return BaseResponse.success(PageResponse.empty(page));
        QueryWrapper<NrsCareTask> qw = new QueryWrapper<>();
        qw.in("elderly_id", elderlyIds);
        if (taskStatus != null && !taskStatus.isEmpty()) qw.eq("task_status", taskStatus);
        if (assigneeId != null) qw.eq("assignee_id", assigneeId);
        qw.orderByDesc("scheduled_time");
        return BaseResponse.success(PageResponse.of(careTaskService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/care-task")
    public BaseResponse<Long> saveCareTask(@RequestBody NrsCareTask entity) {
        careTaskService.save(entity);
        return BaseResponse.success(entity.getTaskId());
    }

    @PutMapping("/care-task/{id}/status")
    public BaseResponse<Boolean> updateCareTaskStatus(@PathVariable Long id, @RequestParam String taskStatus) {
        NrsCareTask entity = new NrsCareTask();
        entity.setTaskId(id);
        entity.setTaskStatus(taskStatus);
        return BaseResponse.success(careTaskService.updateById(entity));
    }

    @GetMapping("/bed-transfer/list")
    public BaseResponse<PageResponse<NrsBedTransfer>> listBedTransfers(@RequestParam Long orgId, PageRequest page) {
        List<Long> elderlyIds = getElderlyIdsByOrg(orgId);
        if (elderlyIds.isEmpty()) return BaseResponse.success(PageResponse.empty(page));
        QueryWrapper<NrsBedTransfer> qw = new QueryWrapper<>();
        qw.in("elderly_id", elderlyIds);
        qw.orderByDesc("created_at");
        return BaseResponse.success(PageResponse.of(bedTransferService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    // ====================== 5. 用药管理 ======================

    @GetMapping("/medication/list")
    public BaseResponse<PageResponse<MedMedication>> listMedications(@RequestParam Long orgId,
                                                                      @RequestParam(required = false) Long elderlyId,
                                                                      PageRequest page) {
        List<Long> elderlyIds = elderlyId != null ? Collections.singletonList(elderlyId) : getElderlyIdsByOrg(orgId);
        if (elderlyIds.isEmpty()) return BaseResponse.success(PageResponse.empty(page));
        QueryWrapper<MedMedication> qw = new QueryWrapper<>();
        qw.in("elderly_id", elderlyIds);
        qw.orderByDesc("medication_id");
        return BaseResponse.success(PageResponse.of(medicationService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/medication")
    public BaseResponse<Long> saveMedication(@RequestBody MedMedication entity) {
        medicationService.save(entity);
        return BaseResponse.success(entity.getMedicationId());
    }

    @PutMapping("/medication/{id}")
    public BaseResponse<Boolean> updateMedication(@PathVariable Long id, @RequestBody MedMedication entity) {
        entity.setMedicationId(id);
        return BaseResponse.success(medicationService.updateById(entity));
    }

    // ====================== 6. 外出管理 ======================

    @GetMapping("/outing/list")
    public BaseResponse<?> listOutings(
            @RequestParam(defaultValue = "1") Integer orgId,
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT o.outing_id AS outingId, o.elderly_id AS elderlyId, " +
                "re.elderly_name AS elderlyName, fb.bed_no AS bedNo, " +
                "o.accompany_name AS accompanyName, o.accompany_phone AS accompanyPhone, " +
                "CONCAT(o.outing_date, '~', COALESCE(o.end_date, o.outing_date)) AS dateRange, " +
                "o.status, o.outing_reason AS outingReason, " +
                "o.accompany_type AS accompanyType, o.accompany_address AS accompanyAddress, " +
                "o.created_at AS createdAt, o.accompany_person AS accompanyPerson, " +
                "su.real_name AS registrarName, " +
                "o.expected_return AS expectedReturn, o.actual_return AS actualReturn " +
                "FROM nrs_outing o " +
                "LEFT JOIN res_elderly re ON o.elderly_id = re.elderly_id " +
                "LEFT JOIN fac_bed fb ON re.bed_id = fb.bed_id " +
                "LEFT JOIN sys_user su ON o.registrar_id = su.user_id " +
                "WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (elderlyName != null && !elderlyName.isEmpty()) {
                sql.append(" AND re.elderly_name LIKE ?");
                params.add("%" + elderlyName + "%");
            }
            if (status != null && !status.isEmpty()) {
                sql.append(" AND o.status = ?");
                params.add(status);
            }
            if (startDate != null && !startDate.isEmpty()) {
                sql.append(" AND o.created_at >= ?");
                params.add(startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                sql.append(" AND o.created_at <= ?");
                params.add(endDate + " 23:59:59");
            }

            String countSql = "SELECT COUNT(*) FROM (" + sql + ") t";
            long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

            sql.append(" ORDER BY o.outing_id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取外出管理用的老人下拉列表（含姓名+床位）
     */
    @GetMapping("/outing/elderly-options")
    public BaseResponse<?> listOutingElderlyOptions(@RequestParam(defaultValue = "1") Integer orgId) {
        try {
            List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT re.elderly_id AS elderlyId, re.elderly_name AS elderlyName, " +
                "re.id_card AS idCard, fb.bed_no AS bedNo, " +
                "re.emergency_contact AS emergencyContact, re.emergency_phone AS emergencyPhone, " +
                "re.address_before AS addressBefore " +
                "FROM res_elderly re " +
                "LEFT JOIN fac_bed fb ON re.bed_id = fb.bed_id " +
                "WHERE re.status = 1 ORDER BY re.elderly_id ASC");
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/outing")
    public BaseResponse<Long> saveOuting(@RequestBody NrsOuting entity) {
        outingService.save(entity);
        return BaseResponse.success(entity.getOutingId());
    }

    @PostMapping("/outing/{id}/status")
    public BaseResponse<Boolean> updateOutingStatus(@PathVariable Long id, @RequestParam String status) {
        NrsOuting entity = new NrsOuting();
        entity.setOutingId(id);
        entity.setStatus(status);
        return BaseResponse.success(outingService.updateById(entity));
    }

    // ==================== 外出返回登记 ====================
    @PostMapping("/outing/{id}/return")
    public BaseResponse<Boolean> registerReturn(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String description = body.get("description") != null ? body.get("description").toString() : "";
            String images = body.get("images") != null ? body.get("images").toString() : "";
            jdbcTemplate.update(
                "UPDATE nrs_outing SET status='RETURNED', actual_return=NOW(), " +
                "return_description=?, return_images=? WHERE outing_id=?",
                description, images, id);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "返回登记失败: " + e.getMessage()); }
    }

    // ==================== 外出申请审批详情 ====================
    @GetMapping("/outing/{id}")
    public BaseResponse<?> getOutingDetail(@PathVariable Long id) {
        try {
            // 基本信息
            Map<String, Object> detail = jdbcTemplate.queryForMap(
                "SELECT o.outing_id AS outingId, o.elderly_id AS elderlyId, " +
                "o.outing_date AS outingDate, o.end_date AS endDate, " +
                "o.expected_return AS expectedReturn, o.actual_return AS actualReturn, " +
                "o.return_description AS returnDescription, o.return_images AS returnImages, " +
                "o.outing_reason AS outingReason, o.status, " +
                "o.accompany_type AS accompanyType, o.accompany_name AS accompanyName, " +
                "o.accompany_phone AS accompanyPhone, o.accompany_address AS accompanyAddress, " +
                "o.created_at AS createdAt, o.registrar_id AS registrarId, " +
                "re.elderly_name AS elderlyName, re.gender, re.id_card AS idCard, re.phone, " +
                "re.address_before AS addressBefore, re.profile_photo AS avatar, " +
                "re.birthday, re.age, re.marital_status AS maritalStatus, " +
                "re.emergency_contact AS emergencyContact, re.emergency_phone AS emergencyPhone, " +
                "re.check_in_date AS checkInDate, re.caregiver_name AS caregiverName, " +
                "re.care_level_id AS careLevelId, " +
                "re.origin_place AS originPlace, re.household_address AS householdAddress, " +
                "re.nation AS nation, re.political_status AS politicalStatus, " +
                "re.social_security_no AS socialSecurityNo, re.education_level AS educationLevel, " +
                "re.highest_degree AS highestDegree, " +
                "fb.bed_no AS bedNo, fr.room_no AS roomNo, " +
                "su.real_name AS registrarName " +
                "FROM nrs_outing o " +
                "LEFT JOIN res_elderly re ON o.elderly_id = re.elderly_id " +
                "LEFT JOIN fac_bed fb ON re.bed_id = fb.bed_id " +
                "LEFT JOIN fac_room fr ON fb.room_no = fr.room_no " +
                "LEFT JOIN sys_user su ON o.registrar_id = su.user_id " +
                "WHERE o.outing_id = ?", id);

            // 审批流程（模拟3级审批链）
            List<Map<String, Object>> flow = jdbcTemplate.queryForList(
                "SELECT user_id AS userId, real_name AS name, avatar_url AS avatar FROM sys_user WHERE status=1 ORDER BY user_id LIMIT 3");

            // 日志（按时间线累积，每阶段独立追加）
            List<Map<String, Object>> logs = new ArrayList<>();
            String st = (String) detail.get("status");
            // 1. 提交申请（所有状态都有）
            Map<String, Object> logSubmit = new HashMap<>();
            logSubmit.put("time", detail.get("createdAt"));
            logSubmit.put("action", "提交了外出申请");
            logSubmit.put("user", detail.get("registrarName"));
            logs.add(logSubmit);
            // 2. 审批通过（APPROVED 及之后的状态）
            if ("APPROVED".equals(st) || "RETURNED".equals(st) || "OUT".equals(st)) {
                Map<String, Object> logApprove = new HashMap<>();
                logApprove.put("time", detail.get("createdAt"));
                logApprove.put("action", "审批通过");
                logApprove.put("user", "管理员");
                logs.add(logApprove);
            }
            // 3. 驳回（仅 REJECTED）
            if ("REJECTED".equals(st)) {
                Map<String, Object> logReject = new HashMap<>();
                logReject.put("time", detail.get("createdAt"));
                logReject.put("action", "已驳回");
                logReject.put("user", "管理员");
                logs.add(logReject);
            }
            // 4. 返回登记（仅 RETURNED）
            if ("RETURNED".equals(st)) {
                Map<String, Object> logReturn = new HashMap<>();
                logReturn.put("time", detail.get("actualReturn"));
                logReturn.put("action", "完成了返回登记");
                logReturn.put("user", detail.get("registrarName"));
                String desc = (String) detail.get("returnDescription");
                if (desc != null && !desc.isEmpty()) logReturn.put("desc", desc);
                String imgs = (String) detail.get("returnImages");
                if (imgs != null && !imgs.isEmpty()) logReturn.put("images", imgs.split(","));
                logs.add(logReturn);
            }
            detail.put("approvalFlow", flow);
            detail.put("logs", logs);

            return BaseResponse.success(detail);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @PostMapping("/outing/approve")
    public BaseResponse<Boolean> approveOuting(@RequestParam Long id) {
        try {
            NrsOuting entity = new NrsOuting();
            entity.setOutingId(id);
            entity.setStatus("APPROVED");
            outingService.updateById(entity);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "审批失败: " + e.getMessage()); }
    }

    @PostMapping("/outing/reject")
    public BaseResponse<Boolean> rejectOuting(@RequestParam Long id) {
        try {
            NrsOuting entity = new NrsOuting();
            entity.setOutingId(id);
            entity.setStatus("REJECTED");
            outingService.updateById(entity);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "驳回失败: " + e.getMessage()); }
    }

    // ====================== 6b. 外出登记 ======================

    @GetMapping("/outing-register/list")
    public BaseResponse<?> listOutingRegisters(
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long registrarId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT o.outing_id AS outingId, o.elderly_id AS elderlyId, " +
                "re.elderly_name AS elderlyName, fb.bed_no AS bedNo, " +
                "o.outing_date AS outingDate, o.end_date AS endDate, " +
                "su.real_name AS registrarName, " +
                "o.created_at AS createdAt, " +
                "o.expected_return AS expectedReturn, " +
                "o.status, o.extension_date AS extensionDate " +
                "FROM nrs_outing o " +
                "LEFT JOIN res_elderly re ON o.elderly_id = re.elderly_id " +
                "LEFT JOIN fac_bed fb ON re.bed_id = fb.bed_id " +
                "LEFT JOIN sys_user su ON o.registrar_id = su.user_id " +
                "WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (elderlyName != null && !elderlyName.isEmpty()) {
                sql.append(" AND re.elderly_name LIKE ?");
                params.add("%" + elderlyName + "%");
            }
            if (startDate != null && !startDate.isEmpty()) {
                sql.append(" AND o.created_at >= ?");
                params.add(startDate + " 00:00:00");
            }
            if (endDate != null && !endDate.isEmpty()) {
                sql.append(" AND o.created_at <= ?");
                params.add(endDate + " 23:59:59");
            }
            if (registrarId != null && registrarId > 0) {
                sql.append(" AND o.registrar_id = ?");
                params.add(registrarId);
            }
            if (status != null && !status.isEmpty()) {
                sql.append(" AND o.status = ?");
                params.add(status);
            }

            String countSql = "SELECT COUNT(*) FROM (" + sql + ") t";
            long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

            sql.append(" ORDER BY o.outing_id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/outing-register/registrar-options")
    public BaseResponse<?> listRegistrarOptions() {
        try {
            List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT user_id AS userId, real_name AS realName FROM sys_user WHERE status = 1 ORDER BY user_id ASC");
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PutMapping("/outing-register/{id}/extend")
    public BaseResponse<Boolean> extendOuting(@PathVariable Long id,
                                               @RequestBody Map<String, String> body) {
        try {
            String extensionDate = body.get("extensionDate");
            String extensionReason = body.get("extensionReason");
            jdbcTemplate.update(
                "UPDATE nrs_outing SET extension_date = ?, extension_reason = ?, end_date = ?, status = 'OUT' WHERE outing_id = ?",
                extensionDate, extensionReason, extensionDate, id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "延期失败: " + e.getMessage());
        }
    }

    // ====================== 7. 健康监测 ======================

    @GetMapping("/vital-sign/list")
    public BaseResponse<PageResponse<ResHealthRecord>> listVitalSigns(@RequestParam Long orgId,
                                                                       @RequestParam(required = false) Long elderlyId,
                                                                       PageRequest page) {
        List<Long> elderlyIds = elderlyId != null ? Collections.singletonList(elderlyId) : getElderlyIdsByOrg(orgId);
        if (elderlyIds.isEmpty()) return BaseResponse.success(PageResponse.empty(page));
        QueryWrapper<ResHealthRecord> qw = new QueryWrapper<>();
        qw.in("elderly_id", elderlyIds);
        qw.orderByDesc("record_time");
        return BaseResponse.success(PageResponse.of(healthRecordService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/vital-sign")
    public BaseResponse<Long> saveVitalSign(@RequestBody ResHealthRecord entity) {
        healthRecordService.save(entity);
        return BaseResponse.success(entity.getRecordId());
    }

    // ====================== 7.5 家属端 - 健康档案 ======================

    /**
     * 根据家属用户ID获取关联的老人信息
     */
    @GetMapping("/family-elderly")
    public BaseResponse<?> getFamilyElderly(@RequestParam Long userId) {
        try {
            // 查询家属关联的老人信息（含老人详情+家属联系方式）
            Map<String, Object> result = jdbcTemplate.queryForMap(
                "SELECT e.elderly_id AS elderlyId, e.elderly_name AS elderlyName, " +
                "e.gender, e.birthday, e.nation, e.origin_place, e.household_address, " +
                "e.phone AS elderlyPhone, e.care_level_id AS careLevelId, e.bed_id AS bedId, " +
                "e.check_in_date AS checkInDate, e.profile_photo AS profilePhoto, " +
                "fc.family_name AS familyName, fc.relationship, fc.phone AS familyPhone, " +
                "fc.id_card AS idCard, fc.address AS familyAddress, fc.gender AS familyGender " +
                "FROM res_family_contact fc " +
                "LEFT JOIN res_elderly e ON fc.elderly_id = e.elderly_id " +
                "WHERE fc.user_id = ? AND (e.status = 1 OR e.status IS NULL) " +
                "ORDER BY fc.is_guardian DESC LIMIT 1", userId);
            // 分离老人信息和家属信息
            Map<String, Object> elderlyInfo = new java.util.HashMap<>();
            Map<String, Object> contactInfo = new java.util.HashMap<>();
            for (Map.Entry<String, Object> entry : result.entrySet()) {
                String key = entry.getKey();
                Object val = entry.getValue();
                if ("familyName".equals(key) || "relationship".equals(key) || "familyPhone".equals(key) ||
                    "idCard".equals(key) || "familyAddress".equals(key) || "familyGender".equals(key)) {
                    contactInfo.put(key, val);
                } else {
                    elderlyInfo.put(key, val);
                }
            }
            Map<String, Object> data = new java.util.HashMap<>();
            data.put("elderlyInfo", elderlyInfo);
            data.put("contactInfo", contactInfo);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取健康档案（nrs_health_record）
     */
    @GetMapping("/health-archive")
    public BaseResponse<?> getHealthArchive(@RequestParam Long elderlyId) {
        try {
            // 老人基本信息
            Map<String, Object> elderInfo = jdbcTemplate.queryForMap(
                "SELECT e.elderly_id AS elderlyId, e.elderly_name AS elderlyName, " +
                "e.gender, e.birthday, e.nation, e.origin_place, e.household_address, " +
                "e.phone, e.id_card AS idCard, e.care_level_id AS careLevelId, e.bed_id AS bedId, " +
                "e.check_in_date AS checkInDate, e.profile_photo AS avatar, " +
                "e.medical_history, e.allergy_info AS allergyInfo, " +
                "cl.level_name AS careLevelName, fb.bed_no AS bedNo " +
                "FROM res_elderly e " +
                "LEFT JOIN sys_care_level cl ON e.care_level_id = cl.level_id " +
                "LEFT JOIN fac_bed fb ON e.bed_id = fb.bed_id " +
                "WHERE e.elderly_id = ?", elderlyId);

            // 健康档案详情
            List<Map<String, Object>> hrList = jdbcTemplate.queryForList(
                "SELECT * FROM nrs_health_record WHERE elderly_id = ? ORDER BY id DESC LIMIT 1", elderlyId);
            Map<String, Object> healthRecord = hrList.isEmpty() ? new HashMap<>() : hrList.get(0);

            Map<String, Object> result = new HashMap<>();
            result.put("elderlyInfo", elderInfo);
            result.put("healthRecord", healthRecord);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ====================== 8. 膳食管理 ======================

    @GetMapping("/meal/list")
    public BaseResponse<PageResponse<DtyMealRecord>> listMeals(@RequestParam Long orgId,
                                                                @RequestParam(required = false) Long elderlyId,
                                                                @RequestParam(required = false) String mealType,
                                                                PageRequest page) {
        QueryWrapper<DtyMealRecord> qw = new QueryWrapper<>();
        qw.eq("org_id", orgId);
        if (elderlyId != null) qw.eq("elderly_id", elderlyId);
        if (mealType != null && !mealType.isEmpty()) qw.eq("meal_type", mealType);
        qw.orderByDesc("meal_id");
        return BaseResponse.success(PageResponse.of(mealRecordService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @GetMapping("/ingredient/list")
    public BaseResponse<PageResponse<DtyIngredient>> listIngredients(@RequestParam Long orgId, PageRequest page) {
        return BaseResponse.success(PageResponse.of(ingredientService.page(new Page<>(page.getPageNum(), page.getPageSize()),
                new QueryWrapper<DtyIngredient>().eq("org_id", orgId).orderByDesc("ingredient_id"))));
    }

    @PostMapping("/meal")
    public BaseResponse<Long> saveMeal(@RequestBody DtyMealRecord entity) {
        mealRecordService.save(entity);
        return BaseResponse.success(entity.getMealId());
    }

    @GetMapping("/supplier/list")
    public BaseResponse<PageResponse<DtySupplier>> listSuppliers(@RequestParam Long orgId, PageRequest page) {
        return BaseResponse.success(PageResponse.of(supplierService.page(new Page<>(page.getPageNum(), page.getPageSize()),
                new QueryWrapper<DtySupplier>().eq("org_id", orgId).orderByDesc("supplier_id"))));
    }

    // ====================== 9. 费用管理 ======================

    @GetMapping("/transaction/list")
    public BaseResponse<PageResponse<FinTransaction>> listTransactions(@RequestParam Long orgId,
                                                                        @RequestParam(required = false) String transactionType,
                                                                        PageRequest page) {
        QueryWrapper<FinTransaction> qw = new QueryWrapper<>();
        qw.eq("org_id", orgId);
        if (transactionType != null && !transactionType.isEmpty()) qw.eq("transaction_type", transactionType);
        qw.orderByDesc("transaction_date");
        return BaseResponse.success(PageResponse.of(transactionService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @GetMapping("/transaction/stats")
    public BaseResponse<Map<String, BigDecimal>> transactionStats(@RequestParam Long orgId,
                                                                   @RequestParam(required = false) String startDate,
                                                                   @RequestParam(required = false) String endDate) {
        QueryWrapper<FinTransaction> qw = new QueryWrapper<>();
        qw.eq("org_id", orgId);
        if (startDate != null) qw.ge("transaction_date", startDate);
        if (endDate != null) qw.le("transaction_date", endDate);
        qw.select("transaction_type, sum(amount) as total");
        qw.groupBy("transaction_type");
        Map<String, BigDecimal> map = new HashMap<>();
        for (Map<String, Object> row : transactionService.listMaps(qw)) {
            map.put(String.valueOf(row.get("transaction_type")), (BigDecimal) row.get("total"));
        }
        return BaseResponse.success(map);
    }

    @PostMapping("/transaction")
    public BaseResponse<Long> saveTransaction(@RequestBody FinTransaction entity) {
        transactionService.save(entity);
        return BaseResponse.success(entity.getTransactionId());
    }

    // ====================== 10. 员工与排班管理 ======================

    @GetMapping("/staff/list")
    public BaseResponse<PageResponse<SysUser>> listStaff(@RequestParam Long orgId,
                                                          @RequestParam(required = false) String keyword,
                                                          PageRequest page) {
        QueryWrapper<SysUser> qw = new QueryWrapper<>();
        qw.eq("org_id", orgId);
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like("real_name", keyword).or().like("phone", keyword));
        }
        qw.orderByDesc("user_id");
        return BaseResponse.success(PageResponse.of(userService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/staff")
    public BaseResponse<Long> saveStaff(@RequestBody SysUser entity) {
        userService.save(entity);
        return BaseResponse.success(entity.getUserId());
    }

    @GetMapping("/attendance/list")
    public BaseResponse<PageResponse<HrAttendance>> listAttendance(@RequestParam Long orgId,
                                                                    @RequestParam(required = false) Long userId,
                                                                    PageRequest page) {
        QueryWrapper<HrAttendance> qw = new QueryWrapper<>();
        qw.eq("org_id", orgId);
        if (userId != null) qw.eq("user_id", userId);
        qw.orderByDesc("attendance_date");
        return BaseResponse.success(PageResponse.of(attendanceService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @GetMapping("/salary/list")
    public BaseResponse<PageResponse<HrSalary>> listSalary(@RequestParam Long orgId,
                                                            @RequestParam(required = false) Long userId,
                                                            PageRequest page) {
        QueryWrapper<HrSalary> qw = new QueryWrapper<>();
        qw.eq("org_id", orgId);
        if (userId != null) qw.eq("user_id", userId);
        qw.orderByDesc("salary_id");
        return BaseResponse.success(PageResponse.of(salaryService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    // ====================== 11. 巡检/查房管理 ======================

    @GetMapping("/ward-round/list")
    public BaseResponse<PageResponse<MedWardRound>> listWardRounds(@RequestParam Long orgId,
                                                                    @RequestParam(required = false) Long elderlyId,
                                                                    PageRequest page) {
        List<Long> elderlyIds = elderlyId != null ? Collections.singletonList(elderlyId) : getElderlyIdsByOrg(orgId);
        if (elderlyIds.isEmpty()) return BaseResponse.success(PageResponse.empty(page));
        QueryWrapper<MedWardRound> qw = new QueryWrapper<>();
        qw.in("elderly_id", elderlyIds);
        qw.orderByDesc("round_date", "round_time");
        return BaseResponse.success(PageResponse.of(wardRoundService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PostMapping("/ward-round")
    public BaseResponse<Long> saveWardRound(@RequestBody MedWardRound entity) {
        wardRoundService.save(entity);
        return BaseResponse.success(entity.getRoundId());
    }

    @GetMapping("/night-patrol/list")
    public BaseResponse<?> listNightPatrols(
            @RequestParam(defaultValue = "1") Integer orgId,
            @RequestParam(required = false) String reporterName,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT np.patrol_id AS patrolId, " +
                "COALESCE(pa.address_name, fb.bed_no, '未知地点') AS location, " +
                "np.address_id AS addressId, " +
                "CONCAT(np.patrol_date, ' ', np.patrol_time) AS reportTime, " +
                "su.real_name AS reporterName, " +
                "CASE WHEN np.has_abnormal = 1 THEN 1 ELSE 0 END AS status, " +
                "np.remark AS remark, " +
                "pa.qr_code AS qrCode " +
                "FROM nrs_night_patrol np " +
                "LEFT JOIN dty_patrol_address pa ON np.address_id = pa.address_id " +
                "LEFT JOIN fac_bed fb ON np.bed_id = fb.bed_id " +
                "LEFT JOIN sys_user su ON np.patrol_by = su.user_id " +
                "WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (reporterName != null && !reporterName.isEmpty()) { sql.append(" AND su.real_name LIKE ?"); params.add("%" + reporterName + "%"); }
            if (location != null && !location.isEmpty()) { sql.append(" AND COALESCE(pa.address_name, fb.bed_no) LIKE ?"); params.add("%" + location + "%"); }
            if (startDate != null && !startDate.isEmpty()) { sql.append(" AND np.patrol_date >= ?"); params.add(startDate); }
            if (endDate != null && !endDate.isEmpty()) { sql.append(" AND np.patrol_date <= ?"); params.add(endDate); }
            if (status != null) { sql.append(" AND CASE WHEN np.has_abnormal = 1 THEN 1 ELSE 0 END = ?"); params.add(status); }

            String countSql = "SELECT COUNT(*) FROM (" + sql + ") t";
            long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

            sql.append(" ORDER BY np.patrol_id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有启用的巡检地址（不分页，用于下拉选择）
     */
    @GetMapping("/patrol-address/all")
    public BaseResponse<?> listAllPatrolAddresses() {
        try {
            List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT address_id AS addressId, address_name AS addressName, qr_code AS qrCode " +
                "FROM dty_patrol_address WHERE status = 0 ORDER BY sort_order ASC, address_id ASC");
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 新增夜巡记录
     */
    @PostMapping("/night-patrol")
    public BaseResponse<Object> saveNightPatrol(@RequestBody Map<String, Object> body) {
        try {
            Long addressId = body.get("addressId") != null ? ((Number) body.get("addressId")).longValue() : null;
            Integer hasAbnormal = body.get("hasAbnormal") != null ? ((Number) body.get("hasAbnormal")).intValue() : 0;
            String remark = (String) body.getOrDefault("remark", "");
            Long patrolBy = body.get("patrolBy") != null ? ((Number) body.get("patrolBy")).longValue() : null;

            if (addressId == null || addressId <= 0) {
                return BaseResponse.error(400, "请选择巡检地点");
            }

            // 获取当前日期时间
            java.util.Map<String, Object> nowRow = jdbcTemplate.queryForMap("SELECT NOW() AS now");
            java.sql.Timestamp nowTs = (java.sql.Timestamp) nowRow.get("now");
            java.time.LocalDate today = nowTs.toLocalDateTime().toLocalDate();
            java.time.LocalTime time = nowTs.toLocalDateTime().toLocalTime();

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(conn -> {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO nrs_night_patrol (elderly_id, bed_id, address_id, patrol_date, patrol_time, has_abnormal, remark, patrol_by) " +
                    "VALUES (0, 0, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setLong(1, addressId);
                ps.setDate(2, java.sql.Date.valueOf(today));
                ps.setTime(3, java.sql.Time.valueOf(time));
                ps.setInt(4, hasAbnormal);
                ps.setString(5, remark);
                if (patrolBy != null) ps.setLong(6, patrolBy); else ps.setNull(6, Types.BIGINT);
                return ps;
            }, keyHolder);

            Long newId = keyHolder.getKey().longValue();
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("patrolId", newId);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    // ====================== 12. 事件/事故管理 ======================

    @GetMapping("/approval/list")
    public BaseResponse<PageResponse<AppApproval>> listApprovals(@RequestParam Long orgId,
                                                                  @RequestParam(required = false) String approvalType,
                                                                  @RequestParam(required = false) String status,
                                                                  PageRequest page) {
        QueryWrapper<AppApproval> qw = new QueryWrapper<>();
        qw.eq("org_id", orgId);
        if (approvalType != null && !approvalType.isEmpty()) qw.eq("approval_type", approvalType);
        if (status != null && !status.isEmpty()) qw.eq("status", status);
        qw.orderByDesc("created_at");
        return BaseResponse.success(PageResponse.of(approvalService.page(new Page<>(page.getPageNum(), page.getPageSize()), qw)));
    }

    @PutMapping("/approval/{id}/status")
    public BaseResponse<Boolean> updateApprovalStatus(@PathVariable Long id, @RequestParam String status, @RequestParam(required = false) String finalOpinion) {
        AppApproval entity = new AppApproval();
        entity.setApprovalId(id);
        entity.setStatus(status);
        entity.setFinalOpinion(finalOpinion);
        return BaseResponse.success(approvalService.updateById(entity));
    }

    @GetMapping("/activity/list")
    public BaseResponse<PageResponse<ActActivity>> listActivities(@RequestParam Long orgId, PageRequest page) {
        return BaseResponse.success(PageResponse.of(activityService.page(new Page<>(page.getPageNum(), page.getPageSize()),
                new QueryWrapper<ActActivity>().eq("org_id", orgId).orderByDesc("activity_date"))));
    }

    @GetMapping("/evaluation/list")
    public BaseResponse<PageResponse<QlyEvaluation>> listEvaluations(@RequestParam Long orgId, PageRequest page) {
        return BaseResponse.success(PageResponse.of(evaluationService.page(new Page<>(page.getPageNum(), page.getPageSize()),
                new QueryWrapper<QlyEvaluation>().eq("org_id", orgId).orderByDesc("eval_date"))));
    }

    // ====================== 13. 任务管理（任务看板） ======================

    @Autowired private javax.sql.DataSource dataSource;

    /**
     * 任务看板列表 — 支持按负责人、状态筛选，返回 camelCase 字段
     */
    @GetMapping("/task/board")
    public BaseResponse<Map<String, Object>> taskBoard(
            @RequestParam Long orgId,
            @RequestParam(required = false) String assigneeName,
            @RequestParam(required = false) Integer status,
            PageRequest page) {
        try (java.sql.Connection conn = dataSource.getConnection()) {
            // 构建条件
            StringBuilder where = new StringBuilder(" WHERE t.org_id = ?");
            List<Object> params = new ArrayList<>();
            params.add(orgId);
            if (assigneeName != null && !assigneeName.isEmpty()) {
                where.append(" AND t.assignee_name LIKE ?");
                params.add("%" + assigneeName + "%");
            }
            if (status != null) {
                where.append(" AND t.status = ?");
                params.add(status);
            }

            // 总数
            String countSql = "SELECT COUNT(*) FROM dty_task t" + where;
            long total = 0;
            try (java.sql.PreparedStatement ps = conn.prepareStatement(countSql)) {
                for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) total = rs.getLong(1);
                }
            }

            // 分页查询
            String dataSql = "SELECT t.task_id AS taskId, t.task_name AS taskName, t.task_type AS taskType, " +
                    "t.assignee_id AS assigneeId, t.assignee_name AS assigneeName, t.status, t.priority, " +
                    "t.deadline, t.description, t.created_at AS createdAt, t.updated_at AS updatedAt " +
                    "FROM dty_task t" + where + " ORDER BY t.task_id DESC LIMIT ? OFFSET ?";
            List<Map<String, Object>> list = new ArrayList<>();
            try (java.sql.PreparedStatement ps = conn.prepareStatement(dataSql)) {
                int idx = 1;
                for (Object p : params) ps.setObject(idx++, p);
                ps.setInt(idx++, page.getPageSize().intValue());
                ps.setInt(idx++, (int)((page.getPageNum() - 1) * page.getPageSize()));
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    java.sql.ResultSetMetaData md = rs.getMetaData();
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= md.getColumnCount(); i++) {
                            row.put(md.getColumnLabel(i), rs.getObject(i));
                        }
                        list.add(row);
                    }
                }
            }

            // 各状态统计
            Map<String, Long> stats = new LinkedHashMap<>();
            String statsSql = "SELECT status, COUNT(*) AS cnt FROM dty_task t WHERE t.org_id = ? GROUP BY status";
            try (java.sql.PreparedStatement ps = conn.prepareStatement(statsSql)) {
                ps.setLong(1, orgId);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        stats.put(String.valueOf(rs.getInt("status")), rs.getLong("cnt"));
                    }
                }
            }
            long allCount = stats.values().stream().mapToLong(Long::longValue).sum();
            stats.put("all", allCount);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            result.put("stats", stats);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ====================== 14. 交接记录 ======================

    /**
     * 交接记录列表
     */
    @GetMapping("/handover/list")
    public BaseResponse<Map<String, Object>> handoverList(
            @RequestParam Long orgId,
            @RequestParam(required = false) String handoverName,
            @RequestParam(required = false) String submitterName,
            @RequestParam(required = false) String receiverName,
            @RequestParam(required = false) String receiverPhone,
            @RequestParam(required = false) Integer status,
            PageRequest page) {
        try (java.sql.Connection conn = dataSource.getConnection()) {
            StringBuilder where = new StringBuilder(" WHERE h.org_id = ?");
            List<Object> params = new ArrayList<>();
            params.add(orgId);
            if (handoverName != null && !handoverName.isEmpty()) { where.append(" AND h.handover_name LIKE ?"); params.add("%" + handoverName + "%"); }
            if (submitterName != null && !submitterName.isEmpty()) { where.append(" AND h.submitter_name LIKE ?"); params.add("%" + submitterName + "%"); }
            if (receiverName != null && !receiverName.isEmpty()) { where.append(" AND h.receiver_name LIKE ?"); params.add("%" + receiverName + "%"); }
            if (receiverPhone != null && !receiverPhone.isEmpty()) { where.append(" AND h.receiver_phone LIKE ?"); params.add("%" + receiverPhone + "%"); }
            if (status != null) { where.append(" AND h.status = ?"); params.add(status); }

            // 总数
            String countSql = "SELECT COUNT(*) FROM dty_handover h" + where;
            long total = 0;
            try (java.sql.PreparedStatement ps = conn.prepareStatement(countSql)) {
                for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
                try (java.sql.ResultSet rs = ps.executeQuery()) { if (rs.next()) total = rs.getLong(1); }
            }

            // 列表
            String dataSql = "SELECT h.handover_id AS handoverId, h.handover_name AS handoverName, " +
                    "h.submitter_id AS submitterId, h.submitter_name AS submitterName, " +
                    "h.receiver_id AS receiverId, h.receiver_name AS receiverName, h.receiver_phone AS receiverPhone, " +
                    "h.task_count AS taskCount, h.submit_time AS submitTime, h.status, " +
                    "h.created_at AS createdAt, h.updated_at AS updatedAt " +
                    "FROM dty_handover h" + where + " ORDER BY h.handover_id DESC LIMIT ? OFFSET ?";
            List<Map<String, Object>> list = new ArrayList<>();
            try (java.sql.PreparedStatement ps = conn.prepareStatement(dataSql)) {
                int idx = 1;
                for (Object p : params) ps.setObject(idx++, p);
                ps.setInt(idx++, page.getPageSize().intValue());
                ps.setInt(idx++, (int)((page.getPageNum() - 1) * page.getPageSize()));
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    java.sql.ResultSetMetaData md = rs.getMetaData();
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= md.getColumnCount(); i++) row.put(md.getColumnLabel(i), rs.getObject(i));
                        list.add(row);
                    }
                }
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 交接记录明细列表
     */
    @GetMapping("/handover/{handoverId}/items")
    public BaseResponse<Map<String, Object>> handoverItems(
            @PathVariable Long handoverId,
            @RequestParam(required = false) Integer status,
            PageRequest page) {
        try (java.sql.Connection conn = dataSource.getConnection()) {
            StringBuilder where = new StringBuilder(" WHERE handover_id = ?");
            List<Object> params = new ArrayList<>();
            params.add(handoverId);
            if (status != null) { where.append(" AND status = ?"); params.add(status); }

            String countSql = "SELECT COUNT(*) FROM dty_handover_item" + where;
            long total = 0;
            try (java.sql.PreparedStatement ps = conn.prepareStatement(countSql)) {
                for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
                try (java.sql.ResultSet rs = ps.executeQuery()) { if (rs.next()) total = rs.getLong(1); }
            }

            String dataSql = "SELECT item_id AS itemId, handover_id AS handoverId, task_name AS taskName, status, remark, created_at AS createdAt " +
                    "FROM dty_handover_item" + where + " ORDER BY item_id ASC LIMIT ? OFFSET ?";
            List<Map<String, Object>> list = new ArrayList<>();
            try (java.sql.PreparedStatement ps = conn.prepareStatement(dataSql)) {
                int idx = 1;
                for (Object p : params) ps.setObject(idx++, p);
                ps.setInt(idx++, page.getPageSize().intValue());
                ps.setInt(idx++, (int)((page.getPageNum() - 1) * page.getPageSize()));
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    java.sql.ResultSetMetaData md = rs.getMetaData();
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= md.getColumnCount(); i++) row.put(md.getColumnLabel(i), rs.getObject(i));
                        list.add(row);
                    }
                }
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ==================== 床位更换 ====================

    @GetMapping("/bed-change/list")
    public BaseResponse<?> listBedChanges(
            @RequestParam(defaultValue = "1") Integer orgId,
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String idCard,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT bt.transfer_id AS changeId, bt.elderly_id AS elderlyId, " +
                "re.elderly_name AS elderlyName, re.gender AS gender, re.id_card AS idCard, " +
                "fb1.bed_no AS originalBed, fb2.bed_no AS targetBed, bt.to_bed_id AS toBedId, " +
                "su.real_name AS applicantName, bt.transfer_date AS applyDate, " +
                "bt.status AS status, bt.transfer_reason AS reason " +
                "FROM nrs_bed_transfer bt " +
                "LEFT JOIN res_elderly re ON bt.elderly_id = re.elderly_id " +
                "LEFT JOIN fac_bed fb1 ON bt.from_bed_id = fb1.bed_id " +
                "LEFT JOIN fac_bed fb2 ON bt.to_bed_id = fb2.bed_id " +
                "LEFT JOIN sys_user su ON bt.handler_id = su.user_id " +
                "WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (elderlyName != null && !elderlyName.isEmpty()) { sql.append(" AND re.elderly_name LIKE ?"); params.add("%" + elderlyName + "%"); }
            if (idCard != null && !idCard.isEmpty()) { sql.append(" AND re.id_card = ?"); params.add(idCard); }
            if (gender != null && !gender.isEmpty()) { sql.append(" AND re.gender = ?"); params.add(gender); }
            if (status != null) { sql.append(" AND bt.status = ?"); params.add(status); }

            String countSql = "SELECT COUNT(*) FROM (" + sql + ") t";
            long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

            sql.append(" ORDER BY bt.transfer_date DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/bed-change")
    public BaseResponse<?> saveBedChange(@RequestBody Map<String, Object> body) {
        try {
            Long orgId = body.get("orgId") != null ? Long.valueOf(body.get("orgId").toString()) : 1L;
            Long elderlyId = Long.valueOf(body.get("elderlyId").toString());
            Long fromBedId = body.get("fromBedId") != null ? Long.valueOf(body.get("fromBedId").toString()) : null;
            Long toBedId = body.get("toBedId") != null ? Long.valueOf(body.get("toBedId").toString()) : null;
            String reason = body.get("reason") != null ? body.get("reason").toString() : "";

            // 查询老人真实信息（res_elderly）
            Map<String, Object> elderly = jdbcTemplate.queryForMap(
                "SELECT elderly_name, gender, id_card, bed_id FROM res_elderly WHERE elderly_id = ?", elderlyId);

            Long originalBedId = elderly.get("bed_id") != null ? ((Number) elderly.get("bed_id")).longValue() : null;
            final Long finalFromBedId = (fromBedId != null) ? fromBedId : originalBedId;

            if (body.get("changeId") != null) {
                Long changeId = Long.valueOf(body.get("changeId").toString());
                jdbcTemplate.update("UPDATE nrs_bed_transfer SET to_bed_id=?, transfer_reason=? WHERE transfer_id=?",
                    toBedId, reason, changeId);
                return BaseResponse.success(changeId);
            } else {
                KeyHolder keyHolder = new GeneratedKeyHolder();
                jdbcTemplate.update(conn -> {
                    PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO nrs_bed_transfer (elderly_id, from_bed_id, to_bed_id, transfer_date, transfer_reason, handler_id, status, remark) VALUES (?,?,?,NOW(),?,?,0,'')",
                        Statement.RETURN_GENERATED_KEYS);
                    ps.setLong(1, elderlyId);
                    ps.setLong(2, finalFromBedId);
                    ps.setLong(3, toBedId);
                    ps.setString(4, reason);
                    ps.setLong(5, 1L);
                    return ps;
                }, keyHolder);
                return BaseResponse.success(keyHolder.getKey().longValue());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    // ==================== 巡检地址管理 ====================

    @GetMapping("/patrol-address/list")
    public BaseResponse<PageResponse<Map<String, Object>>> listPatrolAddresses(
            @RequestParam(required = false) String keyword,
            PageRequest page) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT address_id AS addressId, address_name AS addressName, " +
                "qr_code AS qrCode, sort_order AS sortOrder, status, created_at AS createdAt " +
                "FROM dty_patrol_address WHERE 1=1");
            if (keyword != null && !keyword.isEmpty()) {
                sql.append(" AND address_name LIKE '%").append(keyword.replace("'", "''")).append("%'");
            }
            sql.append(" ORDER BY sort_order ASC, address_id DESC");
            sql.append(" LIMIT ").append(page.getPageSize()).append(" OFFSET ").append((page.getPageNum() - 1) * page.getPageSize());

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString());
            Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM dty_patrol_address" +
                (keyword != null && !keyword.isEmpty() ? " WHERE address_name LIKE '%" + keyword.replace("'", "''") + "%'" : ""),
                Long.class);
            com.example.elderlycare.dto.response.PageResponse<Map<String, Object>> pageResp = new com.example.elderlycare.dto.response.PageResponse<>();
            pageResp.setTotal(total != null ? total : 0L);
            pageResp.setCurrent((long) page.getPageNum());
            pageResp.setSize((long) page.getPageSize());
            pageResp.setPages((total != null ? total : 0L + page.getPageSize() - 1) / page.getPageSize());
            pageResp.setRecords(list);
            return BaseResponse.success(pageResp);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/patrol-address")
    public BaseResponse<Object> savePatrolAddress(@RequestBody Map<String, Object> body) {
        try {
            String name = (String) body.get("addressName");
            if (name == null || name.trim().isEmpty()) {
                return BaseResponse.error(400, "地址名称不能为空");
            }
            String qrCode = (String) body.getOrDefault("qrCode", "");
            Integer sortOrder = body.get("sortOrder") != null ? ((Number) body.get("sortOrder")).intValue() : 0;
            Long addressId = body.get("addressId") != null ? ((Number) body.get("addressId")).longValue() : null;

            if (addressId != null && addressId > 0) {
                // 编辑
                int rows = jdbcTemplate.update(
                    "UPDATE dty_patrol_address SET address_name=?, qr_code=?, sort_order=? WHERE address_id=?",
                    name.trim(), qrCode, sortOrder, addressId);
                return rows > 0 ? BaseResponse.success(addressId) : BaseResponse.error(404, "记录不存在");
            } else {
                // 新增
                KeyHolder keyHolder = new GeneratedKeyHolder();
                jdbcTemplate.update(conn -> {
                    PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO dty_patrol_address (address_name, qr_code, sort_order) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, name.trim());
                    ps.setString(2, qrCode);
                    ps.setInt(3, sortOrder);
                    return ps;
                }, keyHolder);
                return BaseResponse.success(keyHolder.getKey().longValue());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/patrol-address/{id}")
    public BaseResponse<Void> deletePatrolAddress(@PathVariable Long id) {
        try {
            int rows = jdbcTemplate.update("DELETE FROM dty_patrol_address WHERE address_id=?", id);
            return rows > 0 ? BaseResponse.success(null) : BaseResponse.error(404, "记录不存在");
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ====================== 15. 精神慰藉 ======================

    @GetMapping("/spiritual-comfort/list")
    public BaseResponse<?> listSpiritualComfort(
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String reportDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT sc.id, sc.elderly_id AS elderlyId, " +
                "re.elderly_name AS elderlyName, fb.bed_no AS bedNo, " +
                "su.real_name AS reporterName, " +
                "sc.report_time AS reportTime, sc.content, " +
                "sc.created_at AS createdAt " +
                "FROM nrs_spiritual_comfort sc " +
                "LEFT JOIN res_elderly re ON sc.elderly_id = re.elderly_id " +
                "LEFT JOIN fac_bed fb ON re.bed_id = fb.bed_id " +
                "LEFT JOIN sys_user su ON sc.reporter_id = su.user_id " +
                "WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (elderlyName != null && !elderlyName.isEmpty()) { sql.append(" AND re.elderly_name LIKE ?"); params.add("%" + elderlyName + "%"); }
            if (reportDate != null && !reportDate.isEmpty()) { sql.append(" AND DATE(sc.report_time) = ?"); params.add(reportDate); }

            String countSql = "SELECT COUNT(*) FROM (" + sql + ") t";
            long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

            sql.append(" ORDER BY sc.id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ====================== 16. 老人文娱 ======================

    @GetMapping("/elderly-entertainment/list")
    public BaseResponse<?> listElderlyEntertainment(
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String reportDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT ee.id, ee.elderly_id AS elderlyId, " +
                "re.elderly_name AS elderlyName, fb.bed_no AS bedNo, " +
                "su.real_name AS reporterName, " +
                "ee.report_time AS reportTime, ee.content, " +
                "ee.created_at AS createdAt " +
                "FROM nrs_elderly_entertainment ee " +
                "LEFT JOIN res_elderly re ON ee.elderly_id = re.elderly_id " +
                "LEFT JOIN fac_bed fb ON re.bed_id = fb.bed_id " +
                "LEFT JOIN sys_user su ON ee.reporter_id = su.user_id " +
                "WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (elderlyName != null && !elderlyName.isEmpty()) { sql.append(" AND re.elderly_name LIKE ?"); params.add("%" + elderlyName + "%"); }
            if (reportDate != null && !reportDate.isEmpty()) { sql.append(" AND DATE(ee.report_time) = ?"); params.add(reportDate); }

            String countSql = "SELECT COUNT(*) FROM (" + sql + ") t";
            long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

            sql.append(" ORDER BY ee.id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ====================== 17. 老人晨练 ======================

    @GetMapping("/elderly-morning-exercise/list")
    public BaseResponse<?> listElderlyMorningExercise(
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String reportDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT me.id, me.elderly_id AS elderlyId, " +
                "re.elderly_name AS elderlyName, fb.bed_no AS bedNo, " +
                "su.real_name AS reporterName, " +
                "me.report_time AS reportTime, me.content, " +
                "me.created_at AS createdAt " +
                "FROM nrs_elderly_morning_exercise me " +
                "LEFT JOIN res_elderly re ON me.elderly_id = re.elderly_id " +
                "LEFT JOIN fac_bed fb ON re.bed_id = fb.bed_id " +
                "LEFT JOIN sys_user su ON me.reporter_id = su.user_id " +
                "WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (elderlyName != null && !elderlyName.isEmpty()) { sql.append(" AND re.elderly_name LIKE ?"); params.add("%" + elderlyName + "%"); }
            if (reportDate != null && !reportDate.isEmpty()) { sql.append(" AND DATE(me.report_time) = ?"); params.add(reportDate); }

            String countSql = "SELECT COUNT(*) FROM (" + sql + ") t";
            long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

            sql.append(" ORDER BY me.id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ====================== 14. 错衣缺衣 ======================

    @GetMapping("/laundry-missing/list")
    public BaseResponse<?> listLaundryMissing(
            @RequestParam(required = false) Long detailId,
            @RequestParam(required = false) String publisherName,
            @RequestParam(required = false) String publishDate,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            // 单条详情模式（编辑回填用）
            if (detailId != null) {
                List<Map<String, Object>> list = jdbcTemplate.queryForList(
                    "SELECT lm.id, lm.publisher_id, u.real_name AS publisherName, " +
                    "lm.publish_time, lm.type, lm.title, lm.content, lm.status, lm.images " +
                    "FROM nrs_laundry_missing lm " +
                    "LEFT JOIN sys_user u ON lm.publisher_id = u.user_id WHERE lm.id=?", detailId);
                if (list.isEmpty()) return BaseResponse.error(404, "记录不存在");
                return BaseResponse.success(list.get(0));
            }

            StringBuilder sql = new StringBuilder(
                "SELECT lm.id, lm.publisher_id, u.real_name AS publisherName, " +
                "lm.publish_time, lm.type, lm.title, lm.content, lm.status, lm.images " +
                "FROM nrs_laundry_missing lm " +
                "LEFT JOIN sys_user u ON lm.publisher_id = u.user_id WHERE 1=1");
            List<Object> params = new ArrayList<>();

            if (publisherName != null && !publisherName.isEmpty()) {
                sql.append(" AND u.real_name LIKE ?");
                params.add("%" + publisherName + "%");
            }
            if (publishDate != null && !publishDate.isEmpty()) {
                sql.append(" AND DATE(lm.publish_time) = ?");
                params.add(publishDate);
            }
            if (type != null && !type.isEmpty()) {
                sql.append(" AND lm.type = ?");
                params.add(type);
            }
            if (status != null && !status.isEmpty()) {
                sql.append(" AND lm.status = ?");
                params.add(status);
            }

            String countSql = "SELECT COUNT(*) FROM (" + sql + ") t";
            long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());

            sql.append(" ORDER BY lm.id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ==================== 洗衣通知 CRUD ====================

    @PostMapping("/laundry-missing")
    public BaseResponse<Long> createLaundryMissing(@RequestBody Map<String, Object> body) {
        try {
            Long publisherId = body.get("publisherId") != null ? Long.valueOf(body.get("publisherId").toString()) : 1L;
            String type = (String) body.getOrDefault("type", "SEND_CLOTHES");
            String title = (String) body.getOrDefault("title", "");
            String content = (String) body.getOrDefault("content", "");
            String images = (String) body.getOrDefault("images", "");

            jdbcTemplate.update(
                "INSERT INTO nrs_laundry_missing (publisher_id, publish_time, type, title, content, status, images) VALUES (?, NOW(), ?, ?, ?, 'DRAFT', ?)",
                publisherId, type, title.isEmpty() ? type : title, content, images
            );
            Long id = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
            return BaseResponse.success(id);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "创建失败: " + e.getMessage());
        }
    }

    // 前端 request.js 仅支持 GET/POST，故更新接口也用 POST（与原 PUT 等价）
    @PostMapping("/laundry-missing/{id}")
    public BaseResponse<Boolean> updateLaundryMissing(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String type = body.get("type") != null ? body.get("type").toString() : null;
            String content = body.get("content") != null ? body.get("content").toString() : null;
            String title = body.get("title") != null ? body.get("title").toString() : null;

            StringBuilder sql = new StringBuilder("UPDATE nrs_laundry_missing SET ");
            List<Object> params = new ArrayList<>();
            if (type != null) { sql.append("type=?, "); params.add(type); }
            if (content != null) { sql.append("content=?, "); params.add(content); }
            if (title != null) { sql.append("title=?, "); params.add(title); }
            if (params.isEmpty()) return BaseResponse.success(true);

            sql.setLength(sql.length() - 2); // 去掉最后的 ", "
            sql.append(" WHERE id=?");
            params.add(id);
            jdbcTemplate.update(sql.toString(), params.toArray());
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @PostMapping("/laundry-missing/{id}/send")
    public BaseResponse<Boolean> sendLaundryMissing(@PathVariable Long id) {
        try {
            jdbcTemplate.update("UPDATE nrs_laundry_missing SET status='SENT' WHERE id=?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "发送失败: " + e.getMessage());
        }
    }

    @PostMapping("/laundry-missing/{id}/recall")
    public BaseResponse<Boolean> recallLaundryMissing(@PathVariable Long id) {
        try {
            jdbcTemplate.update("UPDATE nrs_laundry_missing SET status='RECALLED' WHERE id=?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "撤回失败: " + e.getMessage());
        }
    }

    // 前端 DELETE 走 POST + /delete 后缀（与原 DELETE 等价）
    @PostMapping("/laundry-missing/{id}/delete")
    public BaseResponse<Boolean> deleteLaundryMissing(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM nrs_laundry_missing WHERE id=?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 用药登记 ====================

    /**
     * 用药登记列表（按老人分组，显示药品数和最新登记时间）
     */
    @GetMapping("/medication-register/list")
    public BaseResponse<Map<String, Object>> listMedicationRegister(
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String registerDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT mr.elderly_id AS elderlyId, re.elderly_name AS elderlyName, fb.bed_no AS bedNo, " +
                "MAX(mr.register_date) AS latestDate, " +
                "COUNT(DISTINCT mr.id) AS registerCount, " +
                "(SELECT COUNT(*) FROM nrs_medication_drug md WHERE md.register_id IN (SELECT id FROM nrs_medication_register mr2 WHERE mr2.elderly_id = mr.elderly_id)) AS drugCount, " +
                "su.real_name AS registrarName " +
                "FROM nrs_medication_register mr " +
                "LEFT JOIN res_elderly re ON mr.elderly_id = re.elderly_id " +
                "LEFT JOIN fac_bed fb ON re.bed_id = fb.bed_id " +
                "LEFT JOIN sys_user su ON mr.registrar_id = su.user_id " +
                "WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (elderlyName != null && !elderlyName.isEmpty()) {
                sql.append(" AND re.elderly_name LIKE ?");
                params.add("%" + elderlyName + "%");
            }
            if (registerDate != null && !registerDate.isEmpty()) {
                sql.append(" AND DATE(mr.register_date) = ?");
                params.add(registerDate);
            }
            sql.append(" GROUP BY mr.elderly_id, re.elderly_name, fb.bed_no, su.real_name ORDER BY latestDate DESC");

            String countSql = "SELECT COUNT(*) FROM (" + sql.toString() + ") t";
            Integer total = jdbcTemplate.queryForObject(countSql, Integer.class, params.toArray());
            int offset = (pageNum - 1) * pageSize;
            sql.append(" LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add(offset);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total != null ? total : 0);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 用药登记详情列表（某老人的所有登记记录）
     */
    @GetMapping("/medication-register/detail-list")
    public BaseResponse<Map<String, Object>> listMedicationDetail(
            @RequestParam Long elderlyId,
            @RequestParam(required = false) String registerDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT mr.id, mr.register_date AS registerDate, " +
                "(SELECT COUNT(*) FROM nrs_medication_drug md WHERE md.register_id = mr.id) AS drugCount, " +
                "h.real_name AS handlerName, mr.family_name AS familyName, " +
                "mr.created_at AS createdAt " +
                "FROM nrs_medication_register mr " +
                "LEFT JOIN sys_user h ON mr.handler_id = h.user_id " +
                "WHERE mr.elderly_id = ?");
            List<Object> params = new ArrayList<>();
            params.add(elderlyId);
            if (registerDate != null && !registerDate.isEmpty()) {
                sql.append(" AND DATE(mr.register_date) = ?");
                params.add(registerDate);
            }
            sql.append(" ORDER BY mr.register_date DESC");

            String countSql = "SELECT COUNT(*) FROM nrs_medication_register WHERE elderly_id = ?";
            Integer total = jdbcTemplate.queryForObject(countSql, Integer.class, elderlyId);
            int offset = (pageNum - 1) * pageSize;
            sql.append(" LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add(offset);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total != null ? total : 0);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取某条用药登记的药品明细
     */
    @GetMapping("/medication-register/drugs")
    public BaseResponse<List<Map<String, Object>>> getMedicationDrugs(@RequestParam Long registerId) {
        try {
            List<Map<String, Object>> drugs = jdbcTemplate.queryForList(
                "SELECT id, register_id AS registerId, drug_name AS drugName, quantity, unit, " +
                "expiry_date AS expiryDate, dosage, dosage_unit AS dosageUnit, usage_method AS usageMethod " +
                "FROM nrs_medication_drug WHERE register_id = ?", registerId);
            return BaseResponse.success(drugs);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 新增用药登记（含药品）
     */
    @PostMapping("/medication-register")
    public BaseResponse<Void> createMedicationRegister(@RequestBody Map<String, Object> body) {
        try {
            Long elderlyId = Long.valueOf(body.get("elderlyId").toString());
            Long registrarId = Long.valueOf(body.get("registrarId").toString());
            Long handlerId = body.get("handlerId") != null ? Long.valueOf(body.get("handlerId").toString()) : null;
            String familyName = (String) body.get("familyName");
            String registerDate = (String) body.get("registerDate");

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(conn -> {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO nrs_medication_register (elderly_id, registrar_id, handler_id, family_name, register_date) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setLong(1, elderlyId);
                ps.setLong(2, registrarId);
                if (handlerId != null) ps.setLong(3, handlerId); else ps.setNull(3, java.sql.Types.BIGINT);
                ps.setString(4, familyName);
                ps.setString(5, registerDate);
                return ps;
            }, keyHolder);

            Long registerId = keyHolder.getKey().longValue();

            // 插入药品
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> drugs = (List<Map<String, Object>>) body.get("drugs");
            if (drugs != null && !drugs.isEmpty()) {
                for (Map<String, Object> drug : drugs) {
                    jdbcTemplate.update(
                        "INSERT INTO nrs_medication_drug (register_id, drug_name, quantity, unit, expiry_date, dosage, dosage_unit, usage_method) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        registerId, drug.get("drugName"), drug.get("quantity"), drug.get("unit"),
                        drug.get("expiryDate"), drug.get("dosage"), drug.get("dosageUnit"), drug.get("usageMethod"));
                }
            }
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "创建失败: " + e.getMessage());
        }
    }

    /**
     * 更新用药登记
     */
    @PutMapping("/medication-register/{id}")
    public BaseResponse<Void> updateMedicationRegister(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            Long handlerId = body.get("handlerId") != null ? Long.valueOf(body.get("handlerId").toString()) : null;
            String familyName = (String) body.get("familyName");
            String registerDate = (String) body.get("registerDate");

            jdbcTemplate.update(
                "UPDATE nrs_medication_register SET handler_id=?, family_name=?, register_date=?, updated_at=NOW() WHERE id=?",
                handlerId, familyName, registerDate, id);

            // 更新药品：先删后插
            jdbcTemplate.update("DELETE FROM nrs_medication_drug WHERE register_id=?", id);

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> drugs = (List<Map<String, Object>>) body.get("drugs");
            if (drugs != null && !drugs.isEmpty()) {
                for (Map<String, Object> drug : drugs) {
                    jdbcTemplate.update(
                        "INSERT INTO nrs_medication_drug (register_id, drug_name, quantity, unit, expiry_date, dosage, dosage_unit, usage_method) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        id, drug.get("drugName"), drug.get("quantity"), drug.get("unit"),
                        drug.get("expiryDate"), drug.get("dosage"), drug.get("dosageUnit"), drug.get("usageMethod"));
                }
            }
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除用药登记
     */
    @DeleteMapping("/medication-register/{id}")
    public BaseResponse<Void> deleteMedicationRegister(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM nrs_medication_drug WHERE register_id=?", id);
            int rows = jdbcTemplate.update("DELETE FROM nrs_medication_register WHERE id=?", id);
            return rows > 0 ? BaseResponse.success(null) : BaseResponse.error(404, "记录不存在");
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    /**
     * 获取老人信息（用于详情页头部）
     */
    @GetMapping("/medication-register/elderly-info")
    public BaseResponse<Map<String, Object>> getElderlyInfo(@RequestParam Long elderlyId) {
        try {
            Map<String, Object> info = jdbcTemplate.queryForMap(
                "SELECT e.elderly_id AS elderlyId, e.elderly_name AS elderlyName, e.id_card AS idCard, b.bed_no AS bedNo " +
                "FROM res_elderly e LEFT JOIN fac_bed b ON e.bed_id = b.bed_id WHERE e.elderly_id = ?",
                elderlyId);
            return BaseResponse.success(info);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 药品字典：按关键词搜索（用于用药登记时从库中选择）
     */
    @GetMapping("/drug-master/list")
    public BaseResponse<List<Map<String, Object>>> listDrugMaster(
            @RequestParam(required = false) String keyword) {
        try {
            String sql = "SELECT drug_id AS drugId, drug_name AS drugName, spec, " +
                    "default_unit AS defaultUnit, default_dosage_unit AS defaultDosageUnit, category " +
                    "FROM nrs_drug_master";
            List<Object> args = new ArrayList<>();
            if (keyword != null && !keyword.trim().isEmpty()) {
                sql += " WHERE drug_name LIKE ? OR category LIKE ? OR spec LIKE ?";
                String kw = "%" + keyword.trim() + "%";
                args.add(kw);
                args.add(kw);
                args.add(kw);
            }
            sql += " ORDER BY drug_id LIMIT 200";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, args.toArray());
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 药品字典：新增药品到库（库里没有时由用户自行添加）
     */
    @PostMapping("/drug-master")
    public BaseResponse<Map<String, Object>> createDrugMaster(@RequestBody Map<String, Object> body) {
        try {
            String rawName = (String) body.get("drugName");
            if (rawName == null || rawName.trim().isEmpty()) {
                return BaseResponse.error(400, "药品名称不能为空");
            }
            final String drugName = rawName.trim();
            String spec = (String) body.get("spec");
            String defaultUnit = body.get("defaultUnit") != null ? body.get("defaultUnit").toString() : "盒";
            String defaultDosageUnit = body.get("defaultDosageUnit") != null ? body.get("defaultDosageUnit").toString() : "粒";
            String category = (String) body.get("category");

            // 同名不重复插入
            Integer exist = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM nrs_drug_master WHERE drug_name = ?", Integer.class, drugName);
            if (exist != null && exist > 0) {
                Map<String, Object> one = jdbcTemplate.queryForMap(
                        "SELECT drug_id AS drugId, drug_name AS drugName, spec, default_unit AS defaultUnit, " +
                                "default_dosage_unit AS defaultDosageUnit, category FROM nrs_drug_master WHERE drug_name = ?",
                        drugName);
                return BaseResponse.success(one);
            }

            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(conn -> {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO nrs_drug_master (drug_name, spec, default_unit, default_dosage_unit, category) VALUES (?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, drugName);
                ps.setString(2, spec);
                ps.setString(3, defaultUnit);
                ps.setString(4, defaultDosageUnit);
                ps.setString(5, category);
                return ps;
            }, keyHolder);

            Long drugId = keyHolder.getKey().longValue();
            Map<String, Object> result = new HashMap<>();
            result.put("drugId", drugId);
            result.put("drugName", drugName);
            result.put("spec", spec);
            result.put("defaultUnit", defaultUnit);
            result.put("defaultDosageUnit", defaultDosageUnit);
            result.put("category", category);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "新增失败: " + e.getMessage());
        }
    }

    // ==================== 用药计划接口 ====================

    /**
     * 用药计划列表 - 按老人分组，显示每个老人的用药品种数
     */
    @GetMapping("/medication-plan/list")
    public BaseResponse medicationPlanList(
            @RequestParam(required = false) String elderlyName,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT m.elderly_id AS elderlyId, e.elderly_name AS elderlyName, b.bed_no AS bedNo, " +
                "COUNT(*) AS drugCount " +
                "FROM med_medication m " +
                "LEFT JOIN res_elderly e ON m.elderly_id = e.elderly_id " +
                "LEFT JOIN fac_bed b ON e.bed_id = b.bed_id " +
                "WHERE m.status = 'ACTIVE' "
            );
            if (elderlyName != null && !elderlyName.trim().isEmpty()) {
                sql.append("AND e.elderly_name LIKE '%").append(elderlyName.trim()).append("%' ");
            }
            sql.append("GROUP BY m.elderly_id ORDER BY drugCount DESC");

            // 先查总数
            String countSql = "SELECT COUNT(DISTINCT elderly_id) AS cnt FROM med_medication WHERE status = 'ACTIVE'";
            Integer total = jdbcTemplate.queryForObject(countSql, Integer.class);

            // 分页（用子查询）
            int offset = (pageNum - 1) * pageSize;
            String pagedSql = "SELECT * FROM (" + sql.toString() + ") t LIMIT " + offset + ", " + pageSize;
            List<Map<String, Object>> list = jdbcTemplate.queryForList(pagedSql);

            Map<String, Object> data = new HashMap<>();
            data.put("list", list);
            data.put("total", total != null ? total : 0);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 用药计划详情 - 某老人的所有药品明细（含服药计划）
     */
    @GetMapping("/medication-plan/detail")
    public BaseResponse medicationPlanDetail(
            @RequestParam(required = false) Integer elderlyId,
            @RequestParam(required = false) String elderlyName) {
        try {
            if (elderlyId == null) {
                if (elderlyName == null || elderlyName.trim().isEmpty()) {
                    return BaseResponse.error(400, "缺少 elderlyId 或 elderlyName");
                }
                elderlyId = jdbcTemplate.queryForObject(
                    "SELECT elderly_id FROM res_elderly WHERE elderly_name = ?",
                    Integer.class, elderlyName.trim());
            }
            if (elderlyId == null) {
                return BaseResponse.error(400, "未找到该老人");
            }
            List<Map<String, Object>> drugs = jdbcTemplate.queryForList(
                "SELECT m.medication_id AS id, m.drug_name AS drugName, m.drug_spec AS spec, " +
                "m.quantity, m.unit, m.expiry_date AS expiryDate, m.dosage, m.dosage_unit AS dosageUnit, " +
                "m.usage_method AS usageMethod, m.dosage_plan AS dosagePlan, " +
                "m.frequency, m.route, m.start_date AS startDate, m.end_date AS endDate, m.status " +
                "FROM med_medication m WHERE m.elderly_id = ? ORDER BY m.medication_id",
                elderlyId);

            // 老人信息
            Map<String, Object> info = jdbcTemplate.queryForMap(
                "SELECT e.elderly_name AS elderlyName, b.bed_no AS bedNo " +
                "FROM res_elderly e LEFT JOIN fac_bed b ON e.bed_id = b.bed_id WHERE e.elderly_id = ?",
                elderlyId);

            Map<String, Object> data = new HashMap<>();
            data.put("drugs", drugs);
            data.put("elderlyInfo", info);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 设置服药计划
     */
    @PostMapping("/medication-plan/plan")
    public BaseResponse setDosagePlan(@RequestBody Map<String, Object> body) {
        try {
            Long id = ((Number) body.get("id")).longValue();
            String dosagePlan = (String) body.get("dosagePlan");
            String startDate = (String) body.get("startDate");

            jdbcTemplate.update(
                "UPDATE med_medication SET dosage_plan = ?, start_date = ? WHERE medication_id = ?",
                dosagePlan, startDate, id);

            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "设置失败: " + e.getMessage());
        }
    }

    /**
     * 停止用药
     */
    @PostMapping("/medication-plan/stop")
    public BaseResponse stopMedication(@RequestBody Map<String, Object> body) {
        try {
            Long id = ((Number) body.get("id")).longValue();
            String stopDate = (String) body.get("stopDate");

            jdbcTemplate.update(
                "UPDATE med_medication SET status = 'STOPPED', stop_date = ? WHERE medication_id = ?",
                stopDate, id);

            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    @PostMapping("/medication-plan/update-drug")
    public BaseResponse updateDrug(@RequestBody Map<String, Object> body) {
        try {
            Long id = ((Number) body.get("id")).longValue();
            Object qty = body.get("quantity");
            String unit = (String) body.get("unit");
            String expiryDate = (String) body.get("expiryDate");
            String dosage = (String) body.get("dosage");
            String dosageUnit = (String) body.get("dosageUnit");
            String usageMethod = (String) body.get("usageMethod");
            String startDate = (String) body.get("startDate");
            String endDate = (String) body.get("endDate");

            jdbcTemplate.update(
                "UPDATE med_medication SET quantity=?, unit=?, expiry_date=?, dosage=?, " +
                "dosage_unit=?, usage_method=?, start_date=?, end_date=? WHERE medication_id = ?",
                qty != null ? ((Number) qty).intValue() : 1,
                unit != null ? unit : "盒",
                expiryDate,
                dosage,
                dosageUnit != null ? dosageUnit : "粒",
                usageMethod,
                startDate,
                endDate,
                id);

            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "修改失败: " + e.getMessage());
        }
    }

    @PostMapping("/medication-plan/resume")
    public BaseResponse resumeMedication(@RequestBody Map<String, Object> body) {
        try {
            Long id = ((Number) body.get("id")).longValue();
            jdbcTemplate.update(
                "UPDATE med_medication SET status = 'ACTIVE', stop_date = NULL WHERE medication_id = ?", id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    /**
     * 用药计划 - 按护工分组列表（APP端用药计划首页）
     * 返回每个护工及其所管有用药计划的老人数量
     */
    @GetMapping("/medication-plan/caregiver-list")
    public BaseResponse medicationCaregiverList() {
        try {
            String sql =
                "SELECT c.caregiver_id AS caregiverId, c.staff_name AS caregiverName, c.avatar AS avatarUrl, " +
                "COUNT(DISTINCT e.elderly_id) AS elderlyCount " +
                "FROM sys_caregiver c " +
                "LEFT JOIN res_elderly e ON e.caregiver_name COLLATE utf8mb4_general_ci = c.staff_name COLLATE utf8mb4_general_ci " +
                "GROUP BY c.caregiver_id, c.staff_name HAVING COUNT(DISTINCT e.elderly_id) > 0 ORDER BY c.caregiver_id";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 用药计划 - 某护工所管老人的药品明细（含8/12/16/20四时段剂量）
     * dosage_plan JSON格式: {"8":"3粒","12":"2粒","16":"3粒","20":"2粒"}
     */
    @GetMapping("/medication-plan/caregiver-elderly")
    public BaseResponse medicationCaregiverElderly(@RequestParam String caregiverName) {
        try {
            // 1. 该护工所管的全部老人列表（含无用药的，前端会显示"暂无用药计划"）
            List<Map<String, Object>> elderlyList = jdbcTemplate.queryForList(
                "SELECT DISTINCT e.elderly_id AS elderlyId, e.elderly_name AS elderlyName, b.bed_no AS bedNo " +
                "FROM res_elderly e " +
                "LEFT JOIN fac_bed b ON e.bed_id = b.bed_id " +
                "WHERE e.caregiver_name COLLATE utf8mb4_general_ci = ? " +
                "ORDER BY e.elderly_name", caregiverName);

            // 2. 查每个老人的药品明细
            for (Map<String, Object> elderly : elderlyList) {
                Integer elderlyId = ((Number) elderly.get("elderlyId")).intValue();
                List<Map<String, Object>> drugs = jdbcTemplate.queryForList(
                    "SELECT m.medication_id AS id, m.drug_name AS drugName, m.dosage_plan AS dosagePlan, " +
                    "m.dosage, m.dosage_unit AS dosageUnit, m.quantity, m.unit " +
                    "FROM med_medication m WHERE m.elderly_id = ? AND m.status = 'ACTIVE' ORDER BY m.medication_id",
                    elderlyId);
                elderly.put("drugs", drugs);
            }

            // 3. 护工摘要信息（所管老人数 = 全部关联老人）
            Map<String, Object> caregiverInfo = jdbcTemplate.queryForMap(
                "SELECT c.caregiver_id AS caregiverId, c.staff_name AS caregiverName, " +
                "(SELECT COUNT(DISTINCT e2.elderly_id) FROM res_elderly e2 " +
                " WHERE e2.caregiver_name COLLATE utf8mb4_general_ci = c.staff_name COLLATE utf8mb4_general_ci) AS elderlyCount " +
                "FROM sys_caregiver c WHERE c.staff_name = ?", caregiverName);

            Map<String, Object> data = new HashMap<>();
            data.put("caregiverInfo", caregiverInfo);
            data.put("elderlyList", elderlyList);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ====================== 健康档案模块 ======================

    /**
     * 健康档案列表（按老人维度）
     */
    @GetMapping("/health-archive/list")
    public BaseResponse<?> healthArchiveList(
            @RequestParam(defaultValue = "0") Integer orgId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String bedNo,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT e.elderly_id AS elderlyId, e.elderly_name AS elderlyName, " +
                "e.gender, e.id_card AS idCard, e.profile_photo AS avatar, " +
                "fb.bed_no AS bedNo " +
                "FROM res_elderly e " +
                "LEFT JOIN fac_bed fb ON e.bed_id = fb.bed_id " +
                "WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (keyword != null && !keyword.isEmpty()) { sql.append(" AND e.elderly_name LIKE ?"); params.add("%" + keyword + "%"); }
            if (bedNo != null && !bedNo.isEmpty()) { sql.append(" AND fb.bed_no = ?"); params.add(bedNo); }

            String countSql = "SELECT COUNT(*) " + sql.substring(sql.indexOf(" FROM "));
            Integer total = jdbcTemplate.queryForObject(countSql, params.toArray(), Integer.class);

            sql.append(" ORDER BY e.elderly_id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> result = new HashMap<>();
            result.put("records", list);
            result.put("total", total);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取健康档案详情
     */
    @GetMapping("/health-archive/detail")
    public BaseResponse<?> healthArchiveDetail(
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) String elderlyName) {
        try {
            // 查老人基本信息
            String elderSql = "SELECT e.elderly_id AS elderlyId, e.elderly_name AS elderlyName, " +
                "e.gender, e.id_card AS idCard, e.profile_photo AS avatar, e.birthday AS birthDate, " +
                "e.phone, fb.bed_no AS bedNo " +
                "FROM res_elderly e LEFT JOIN fac_bed fb ON e.bed_id = fb.bed_id WHERE 1=1";
            if (elderlyId != null) {
                elderSql += " AND e.elderly_id = " + elderlyId;
            } else if (elderlyName != null && !elderlyName.isEmpty()) {
                elderSql += " AND e.elderly_name = '" + elderlyName.replace("'", "''") + "'";
            }
            Map<String, Object> elderInfo = jdbcTemplate.queryForMap(elderSql);

            // 查健康档案
            Long eid = ((Number) elderInfo.get("elderlyId")).longValue();
            List<Map<String, Object>> hrList = jdbcTemplate.queryForList(
                "SELECT * FROM nrs_health_record WHERE elderly_id = ? ORDER BY id DESC LIMIT 1", eid);
            Map<String, Object> healthRecord = hrList.isEmpty() ? new HashMap<>() : hrList.get(0);

            Map<String, Object> result = new HashMap<>();
            result.put("elderlyInfo", elderInfo);
            result.put("healthRecord", healthRecord);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 保存健康档案
     */
    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return null;
        String s = val.toString().trim();
        if (s.isEmpty()) return null;
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void ensureColumn(String table, String column, String definition) {
        try {
            jdbcTemplate.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        } catch (Exception e) {
            // 列已存在则忽略
        }
    }

    private void ensureTable(String table, String definition) {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS " + table + " (" + definition + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        } catch (Exception e) {
            // 表已存在则忽略
        }
    }

    private Integer toInt(Object val) {
        if (val == null) return null;
        String s = val.toString().trim();
        if (s.isEmpty()) return null;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String toStr(Object val) {
        if (val == null) return null;
        String s = val.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private Long toLong(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).longValue();
        try {
            return Long.parseLong(val.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @PostMapping("/health-archive/save")
    public BaseResponse<?> saveHealthArchive(@RequestBody Map<String, Object> body) {
        try {
            Long elderlyId = Long.valueOf(body.get("elderlyId").toString());
            Integer orgId = body.get("orgId") != null ? ((Number) body.get("orgId")).intValue() : 1;

            // 检查是否已有记录
            List<Map<String, Object>> existing = jdbcTemplate.queryForList(
                "SELECT id FROM nrs_health_record WHERE elderly_id = ?", elderlyId);

            if (!existing.isEmpty()) {
                // 更新
                Long recordId = ((Number) existing.get(0).get("id")).longValue();
                jdbcTemplate.update(
                    "UPDATE nrs_health_record SET name=?, gender=?, ethnicity=?, age=?, birth_date=?, " +
                    "phone=?, marital_status=?, education=?, height=?, weight=?, blood_type=?, id_card=?, " +
                    "disease_history=?, medication_history=?, family_disease_history=?, allergy_info=?, " +
                    "smoking=?, drinking=?, exercise=?, diet=?, temperature=?, pulse=?, respiration=?, " +
                    "blood_pressure=?, height_exam=?, weight_exam=?, bmi=?, past_diseases=?, current_symptoms=?, " +
                    "diagnosis=?, doctor_advice=?, attachments=? WHERE id=?",
                    body.get("name"), body.get("gender"), body.get("ethnicity"),
                    toInt(body.get("age")),
                    toStr(body.get("birthDate")), body.get("phone"), body.get("maritalStatus"),
                    body.get("education"), toBigDecimal(body.get("height")), toBigDecimal(body.get("weight")),
                    body.get("bloodType"), body.get("idCard"),
                    body.get("diseaseHistory"), body.get("medicationHistory"),
                    body.get("familyDiseaseHistory"), body.get("allergyInfo"),
                    body.get("smoking"), body.get("drinking"), body.get("exercise"),
                    body.get("diet"), body.get("temperature"), body.get("pulse"),
                    body.get("respiration"), body.get("bloodPressure"),
                    toBigDecimal(body.get("heightExam")), toBigDecimal(body.get("weightExam")), toBigDecimal(body.get("bmi")),
                    body.get("pastDiseases"), body.get("currentSymptoms"),
                    body.get("diagnosis"), body.get("doctorAdvice"), body.get("attachments"),
                    recordId);
            } else {
                // 新增
                KeyHolder keyHolder = new GeneratedKeyHolder();
                jdbcTemplate.update(conn -> {
                    PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO nrs_health_record (elderly_id, org_id, name, gender, ethnicity, age, birth_date, " +
                        "phone, marital_status, education, height, weight, blood_type, id_card, " +
                        "disease_history, medication_history, family_disease_history, allergy_info, " +
                        "smoking, drinking, exercise, diet, temperature, pulse, respiration, " +
                        "blood_pressure, height_exam, weight_exam, bmi, past_diseases, current_symptoms, " +
                        "diagnosis, doctor_advice, attachments) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS);
                    ps.setLong(1, elderlyId);
                    ps.setInt(2, orgId);
                    ps.setString(3, (String) body.get("name"));
                    ps.setString(4, (String) body.get("gender"));
                    ps.setString(5, (String) body.get("ethnicity"));
                    Integer ageVal = toInt(body.get("age"));
                    if (ageVal != null) ps.setInt(6, ageVal); else ps.setNull(6, Types.INTEGER);
                    ps.setString(7, toStr(body.get("birthDate")));
                    ps.setString(8, (String) body.get("phone"));
                    ps.setString(9, (String) body.get("maritalStatus"));
                    ps.setString(10, (String) body.get("education"));
                    BigDecimal h = toBigDecimal(body.get("height"));
                    if (h != null) ps.setBigDecimal(11, h); else ps.setNull(11, Types.DECIMAL);
                    BigDecimal w = toBigDecimal(body.get("weight"));
                    if (w != null) ps.setBigDecimal(12, w); else ps.setNull(12, Types.DECIMAL);
                    ps.setString(13, (String) body.get("bloodType"));
                    ps.setString(14, (String) body.get("idCard"));
                    ps.setString(15, (String) body.get("diseaseHistory"));
                    ps.setString(16, (String) body.get("medicationHistory"));
                    ps.setString(17, (String) body.get("familyDiseaseHistory"));
                    ps.setString(18, (String) body.get("allergyInfo"));
                    ps.setString(19, (String) body.get("smoking"));
                    ps.setString(20, (String) body.get("drinking"));
                    ps.setString(21, (String) body.get("exercise"));
                    ps.setString(22, (String) body.get("diet"));
                    ps.setString(23, (String) body.get("temperature"));
                    ps.setString(24, (String) body.get("pulse"));
                    ps.setString(25, (String) body.get("respiration"));
                    ps.setString(26, (String) body.get("bloodPressure"));
                    BigDecimal he = toBigDecimal(body.get("heightExam"));
                    if (he != null) ps.setBigDecimal(27, he); else ps.setNull(27, Types.DECIMAL);
                    BigDecimal we = toBigDecimal(body.get("weightExam"));
                    if (we != null) ps.setBigDecimal(28, we); else ps.setNull(28, Types.DECIMAL);
                    BigDecimal bmi = toBigDecimal(body.get("bmi"));
                    if (bmi != null) ps.setBigDecimal(29, bmi); else ps.setNull(29, Types.DECIMAL);
                    ps.setString(30, (String) body.get("pastDiseases"));
                    ps.setString(31, (String) body.get("currentSymptoms"));
                    ps.setString(32, (String) body.get("diagnosis"));
                    ps.setString(33, (String) body.get("doctorAdvice"));
                    ps.setString(34, (String) body.get("attachments"));
                    return ps;
                }, keyHolder);
            }
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    /**
     * 入院记录列表
     */
    @GetMapping("/admission-record/list")
    public BaseResponse<?> admissionRecordList(@RequestParam Long elderlyId) {
        try {
            List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT id, elderly_id AS elderlyId, admission_date AS admissionDate, " +
                "operator_name AS operatorName, content, created_time AS createdTime " +
                "FROM nrs_admission_record WHERE elderly_id = ? ORDER BY admission_date DESC", elderlyId);
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 新增入院记录
     */
    @PostMapping("/admission-record/save")
    public BaseResponse<?> saveAdmissionRecord(@RequestBody Map<String, Object> body) {
        try {
            jdbcTemplate.update(
                "INSERT INTO nrs_admission_record (elderly_id, org_id, admission_date, operator_name, content) " +
                "VALUES (?, ?, ?, ?, ?)",
                ((Number) body.get("elderlyId")).longValue(),
                body.get("orgId") != null ? ((Number) body.get("orgId")).intValue() : 1,
                body.get("admissionDate"), body.get("operatorName"), body.get("content"));
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    /**
     * 出院记录列表
     */
    @GetMapping("/discharge-record/list")
    public BaseResponse<?> dischargeRecordList(@RequestParam Long elderlyId) {
        try {
            List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT id, elderly_id AS elderlyId, discharge_date AS dischargeDate, " +
                "operator_name AS operatorName, content, created_time AS createdTime " +
                "FROM nrs_discharge_record WHERE elderly_id = ? ORDER BY discharge_date DESC", elderlyId);
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 新增出院记录
     */
    @PostMapping("/discharge-record/save")
    public BaseResponse<?> saveDischargeRecord(@RequestBody Map<String, Object> body) {
        try {
            jdbcTemplate.update(
                "INSERT INTO nrs_discharge_record (elderly_id, org_id, discharge_date, operator_name, content) " +
                "VALUES (?, ?, ?, ?, ?)",
                ((Number) body.get("elderlyId")).longValue(),
                body.get("orgId") != null ? ((Number) body.get("orgId")).intValue() : 1,
                body.get("dischargeDate"), body.get("operatorName"), body.get("content"));
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    /**
     * 体检报告列表
     */
    @GetMapping("/examination-report/list")
    public BaseResponse<?> examinationReportList(
            @RequestParam Long elderlyId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM nrs_examination_report WHERE elderly_id = ?", Integer.class, elderlyId);

            List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT id, elderly_id AS elderlyId, upload_time AS uploadTime, " +
                "uploader_name AS uploaderName, report_items AS reportItems, created_time AS createdTime " +
                "FROM nrs_examination_report WHERE elderly_id = ? " +
                "ORDER BY upload_time DESC LIMIT ? OFFSET ?",
                elderlyId, pageSize, (pageNum - 1) * pageSize);

            Map<String, Object> result = new HashMap<>();
            result.put("records", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 体检报告详情
     */
    @GetMapping("/examination-report/detail")
    public BaseResponse<?> examinationReportDetail(@RequestParam Long id) {
        try {
            Map<String, Object> report = jdbcTemplate.queryForMap(
                "SELECT r.id, r.elderly_id AS elderlyId, r.org_id AS orgId, " +
                "r.upload_time AS uploadTime, r.uploader_name AS uploaderName, " +
                "r.report_items AS reportItems, r.created_time AS createdTime, " +
                "e.elderly_name AS elderlyName, e.id_card AS idCard, e.profile_photo AS avatar, " +
                "fb.bed_no AS bedNo " +
                "FROM nrs_examination_report r " +
                "LEFT JOIN res_elderly e ON r.elderly_id = e.elderly_id " +
                "LEFT JOIN fac_bed fb ON e.bed_id = fb.bed_id " +
                "WHERE r.id = ?", id);
            return BaseResponse.success(report);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 上传体检报告
     */
    @PostMapping("/examination-report/upload")
    public BaseResponse<?> uploadExaminationReport(@RequestBody Map<String, Object> body) {
        try {
            jdbcTemplate.update(
                "INSERT INTO nrs_examination_report (elderly_id, org_id, upload_time, uploader_name, report_items) " +
                "VALUES (?, ?, ?, ?, ?)",
                ((Number) body.get("elderlyId")).longValue(),
                body.get("orgId") != null ? ((Number) body.get("orgId")).intValue() : 1,
                body.get("uploadTime"), body.get("uploaderName"), body.get("reportItems"));
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "上传失败: " + e.getMessage());
        }
    }

    // ==================== 查房记录（新版） ====================

    @GetMapping("/ward-round-record/list")
    public BaseResponse<?> wardRoundRecordList(
            @RequestParam(required = false) Integer orgId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String bedNo,
            @RequestParam(required = false) String timeRange,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT wr.id, wr.elderly_id AS elderlyId, e.elderly_name AS elderlyName, " +
                "e.gender, e.id_card AS idCard, e.profile_photo AS avatar, " +
                "fb.bed_no AS bedNo, wr.record_time AS recordTime, " +
                "wr.operator_name AS operatorName " +
                "FROM nrs_ward_round_record wr " +
                "LEFT JOIN res_elderly e ON wr.elderly_id = e.elderly_id " +
                "LEFT JOIN fac_bed fb ON e.bed_id = fb.bed_id WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (keyword != null && !keyword.isEmpty()) {
                sql.append(" AND e.elderly_name LIKE ?");
                params.add("%" + keyword + "%");
            }
            if (bedNo != null && !bedNo.isEmpty()) {
                sql.append(" AND fb.bed_no LIKE ?");
                params.add("%" + bedNo + "%");
            }

            String countSql = "SELECT COUNT(*) FROM nrs_ward_round_record wr " +
                "LEFT JOIN res_elderly e ON wr.elderly_id = e.elderly_id " +
                "LEFT JOIN fac_bed fb ON e.bed_id = fb.bed_id WHERE 1=1";
            List<Object> countParams = new ArrayList<>();
            if (keyword != null && !keyword.isEmpty()) { countSql += " AND e.elderly_name LIKE ?"; countParams.add("%" + keyword + "%"); }
            if (bedNo != null && !bedNo.isEmpty()) { countSql += " AND fb.bed_no LIKE ?"; countParams.add("%" + bedNo + "%"); }

            Integer total = jdbcTemplate.queryForObject(countSql, Integer.class, countParams.toArray());
            sql.append(" ORDER BY wr.record_time DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Map<String, Object> data = new HashMap<>();
            data.put("total", total);
            data.put("records", records);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/ward-round-record/detail")
    public BaseResponse<?> wardRoundRecordDetail(@RequestParam Long id) {
        try {
            Map<String, Object> record = jdbcTemplate.queryForMap(
                "SELECT wr.id, wr.elderly_id AS elderlyId, e.elderly_name AS elderlyName, " +
                "e.id_card AS idCard, e.profile_photo AS avatar, " +
                "fb.bed_no AS bedNo, wr.record_time AS recordTime, " +
                "wr.operator_name AS operatorName, wr.basic_info AS basicInfo, " +
                "wr.vital_signs AS vitalSigns, wr.doctor_advice AS doctorAdvice " +
                "FROM nrs_ward_round_record wr " +
                "LEFT JOIN res_elderly e ON wr.elderly_id = e.elderly_id " +
                "LEFT JOIN fac_bed fb ON e.bed_id = fb.bed_id " +
                "WHERE wr.id = ?", id);
            return BaseResponse.success(record);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ==================== 房型管理 ====================

    @GetMapping("/room-type/list")
    public BaseResponse<?> roomTypeList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            ensureTable("sys_room_type",
                "type_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "type_name VARCHAR(50) NOT NULL, " +
                "bed_count INT DEFAULT 1, " +
                "bed_price DECIMAL(10,2) DEFAULT 0, " +
                "deposit DECIMAL(10,2) DEFAULT 0, " +
                "description VARCHAR(500), " +
                "creator_name VARCHAR(50), " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP");

            String countSql = "SELECT COUNT(*) FROM sys_room_type";
            Integer total = jdbcTemplate.queryForObject(countSql, Integer.class);

            String listSql = "SELECT t.type_id AS typeId, t.type_name AS typeName, t.bed_count AS bedCount, " +
                    "t.bed_price AS bedPrice, t.deposit AS deposit, t.description AS description, " +
                    "t.creator_name AS creatorName, DATE_FORMAT(t.created_at, '%Y-%m-%d %H:%i:%s') AS createdAt, " +
                    "(SELECT COUNT(*) FROM fac_room r WHERE r.room_type = t.type_name) AS roomCount " +
                    "FROM sys_room_type t ORDER BY t.type_id LIMIT ? OFFSET ?";
            List<Map<String, Object>> records = jdbcTemplate.queryForList(listSql, pageSize, (pageNum - 1) * pageSize);

            Map<String, Object> data = new HashMap<>();
            data.put("total", total);
            data.put("records", records);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/room-type")
    public BaseResponse<?> saveRoomType(@RequestBody Map<String, Object> body) {
        try {
            ensureTable("sys_room_type",
                "type_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "type_name VARCHAR(50) NOT NULL, " +
                "bed_count INT DEFAULT 1, " +
                "bed_price DECIMAL(10,2) DEFAULT 0, " +
                "deposit DECIMAL(10,2) DEFAULT 0, " +
                "description VARCHAR(500), " +
                "creator_name VARCHAR(50), " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP");

            String typeName = toStr(body.get("typeName"));
            int bedCount = toInt(body.get("bedCount"));
            BigDecimal bedPrice = toBigDecimal(body.get("bedPrice"));
            BigDecimal deposit = toBigDecimal(body.get("deposit"));
            String description = toStr(body.get("description"));

            jdbcTemplate.update(
                "INSERT INTO sys_room_type (type_name, bed_count, bed_price, deposit, description, creator_name, created_at) VALUES (?, ?, ?, ?, ?, '张三', NOW())",
                typeName, bedCount > 0 ? bedCount : 1, bedPrice, deposit, description);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @PutMapping("/room-type")
    public BaseResponse<?> updateRoomType(@RequestBody Map<String, Object> body) {
        try {
            Long typeId = toLong(body.get("typeId"));
            String typeName = toStr(body.get("typeName"));
            int bedCount = toInt(body.get("bedCount"));
            BigDecimal bedPrice = toBigDecimal(body.get("bedPrice"));
            BigDecimal deposit = toBigDecimal(body.get("deposit"));
            String description = toStr(body.get("description"));

            jdbcTemplate.update(
                "UPDATE sys_room_type SET type_name=?, bed_count=?, bed_price=?, deposit=?, description=? WHERE type_id=?",
                typeName, bedCount > 0 ? bedCount : 1, bedPrice, deposit, description, typeId);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "修改失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/room-type/{id}")
    public BaseResponse<?> deleteRoomType(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM sys_room_type WHERE type_id = ?", id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 护工管理 ====================

    @GetMapping("/caregiver/list")
    public BaseResponse<?> listCaregivers(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String staffName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String elderlyName
    ) {
        try {
            ensureTable("sys_caregiver",
                "caregiver_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "staff_name VARCHAR(50), phone VARCHAR(20), dept VARCHAR(50), " +
                "position VARCHAR(50), avatar VARCHAR(255), " +
                "creator_name VARCHAR(50), created_at DATETIME");

            StringBuilder sql = new StringBuilder(
                "SELECT c.*, " +
                "(SELECT GROUP_CONCAT(e.elderly_name SEPARATOR '、') FROM res_elderly e WHERE e.caregiver_name COLLATE utf8mb4_general_ci = c.staff_name COLLATE utf8mb4_general_ci) AS served_elderly " +
                "FROM sys_caregiver c WHERE 1=1 ");
            List<Object> params = new ArrayList<>();

            if (toStr(staffName) != null) { sql.append(" AND c.staff_name LIKE ?"); params.add("%" + staffName + "%"); }
            if (toStr(phone) != null) { sql.append(" AND c.phone LIKE ?"); params.add("%" + phone + "%"); }
            if (toStr(position) != null) { sql.append(" AND c.position = ?"); params.add(position); }
            if (toStr(elderlyName) != null) {
                sql.append(" AND EXISTS (SELECT 1 FROM res_elderly e WHERE e.caregiver_name COLLATE utf8mb4_general_ci = c.staff_name COLLATE utf8mb4_general_ci AND e.elderly_name LIKE ?)");
                params.add("%" + elderlyName + "%");
            }

            String countSql = "SELECT COUNT(*) FROM (" + sql.toString() + ") t";
            Integer total = jdbcTemplate.queryForObject(countSql, Integer.class, params.toArray());

            sql.append(" ORDER BY c.caregiver_id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            for (Map<String, Object> r : records) {
                r.put("caregiverId", toLong(r.get("caregiver_id")));
            }

            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("records", records);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/caregiver")
    public BaseResponse<?> saveCaregiver(@RequestBody Map<String, Object> body) {
        try {
            ensureTable("sys_caregiver",
                "caregiver_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "staff_name VARCHAR(50), phone VARCHAR(20), dept VARCHAR(50), " +
                "position VARCHAR(50), avatar VARCHAR(255), " +
                "creator_name VARCHAR(50), created_at DATETIME");

            jdbcTemplate.update(
                "INSERT INTO sys_caregiver (staff_name, phone, dept, position, avatar, creator_name, created_at) VALUES (?, ?, ?, ?, ?, ?, NOW())",
                toStr(body.get("staffName")), toStr(body.get("phone")),
                toStr(body.get("dept")), toStr(body.get("position")),
                toStr(body.get("avatar")), toStr(body.get("creatorName"))
            );
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "添加失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/caregiver/{id}")
    public BaseResponse<?> deleteCaregiver(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM sys_caregiver WHERE caregiver_id = ?", id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 护理服务管理 ====================

    @GetMapping("/care-service/list")
    public BaseResponse<?> listCareServices(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword
    ) {
        try {
            ensureTable("sys_care_service",
                "service_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "service_name VARCHAR(100) NOT NULL, " +
                "description TEXT, " +
                "related_form VARCHAR(100), " +
                "creator_name VARCHAR(50), created_at DATETIME");

            StringBuilder sql = new StringBuilder("SELECT * FROM sys_care_service WHERE 1=1 ");
            List<Object> params = new ArrayList<>();
            if (toStr(keyword) != null) { sql.append(" AND (service_name LIKE ? OR description LIKE ?)"); params.add("%" + keyword + "%"); params.add("%" + keyword + "%"); }

            Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM (" + sql.toString() + ") t", Integer.class, params.toArray());
            sql.append(" ORDER BY service_id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            for (Map<String, Object> r : records) { r.put("serviceId", toLong(r.get("service_id"))); }

            Map<String, Object> data = new HashMap<>();
            data.put("records", records);
            data.put("total", total);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/care-service")
    public BaseResponse<?> saveCareService(@RequestBody Map<String, Object> body) {
        try {
            ensureTable("sys_care_service",
                "service_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "service_name VARCHAR(100) NOT NULL, " +
                "description TEXT, related_form VARCHAR(100), " +
                "creator_name VARCHAR(50), created_at DATETIME");
            jdbcTemplate.update(
                "INSERT INTO sys_care_service (service_name, description, related_form, creator_name, created_at) VALUES (?, ?, ?, ?, NOW())",
                toStr(body.get("serviceName")), toStr(body.get("description")),
                toStr(body.get("relatedForm")), toStr(body.get("creatorName")));
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "添加失败: " + e.getMessage());
        }
    }

    @PutMapping("/care-service/{id}")
    public BaseResponse<?> updateCareService(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            jdbcTemplate.update(
                "UPDATE sys_care_service SET service_name = ?, description = ?, related_form = ? WHERE service_id = ?",
                toStr(body.get("serviceName")), toStr(body.get("description")),
                toStr(body.get("relatedForm")), id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/care-service/{id}")
    public BaseResponse<?> deleteCareService(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM sys_care_service WHERE service_id = ?", id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 护理等级管理（sys_care_level） ====================

    @GetMapping("/sys-care-level/list")
    public BaseResponse<?> listCareLevels(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword
    ) {
        try {
            ensureTable("sys_care_level",
                "level_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "level_name VARCHAR(50) NOT NULL, " +
                "description TEXT, " +
                "creator_name VARCHAR(50), created_at DATETIME");

            StringBuilder sql = new StringBuilder(
                "SELECT l.*, " +
                "(SELECT COUNT(*) FROM res_elderly e WHERE e.care_level_id = l.level_id) AS elderly_count " +
                "FROM sys_care_level l WHERE 1=1 ");
            List<Object> params = new ArrayList<>();
            if (toStr(keyword) != null) { sql.append(" AND (l.level_name LIKE ? OR l.description LIKE ?)"); params.add("%" + keyword + "%"); params.add("%" + keyword + "%"); }

            Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM (" + sql.toString() + ") t", Integer.class, params.toArray());
            sql.append(" ORDER BY l.level_id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            for (Map<String, Object> r : records) { r.put("levelId", toLong(r.get("level_id"))); }

            Map<String, Object> data = new HashMap<>();
            data.put("records", records);
            data.put("total", total);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/sys-care-level")
    public BaseResponse<?> saveCareLevel(@RequestBody Map<String, Object> body) {
        try {
            ensureTable("sys_care_level",
                "level_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "level_name VARCHAR(50) NOT NULL, " +
                "description TEXT, " +
                "creator_name VARCHAR(50), created_at DATETIME");
            jdbcTemplate.update(
                "INSERT INTO sys_care_level (level_name, description, creator_name, created_at) VALUES (?, ?, ?, NOW())",
                toStr(body.get("levelName")), toStr(body.get("description")), toStr(body.get("creatorName")));
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "添加失败: " + e.getMessage());
        }
    }

    @PutMapping("/sys-care-level/{id}")
    public BaseResponse<?> updateCareLevel(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            jdbcTemplate.update(
                "UPDATE sys_care_level SET level_name = ?, description = ? WHERE level_id = ?",
                toStr(body.get("levelName")), toStr(body.get("description")), id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/sys-care-level/{id}")
    public BaseResponse<?> deleteCareLevel(@PathVariable Long id) {
        try {
            // 同时删除关联的护理项目配置
            ensureTable("sys_care_level_item",
                "item_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "level_id BIGINT, service_id BIGINT, " +
                "service_name VARCHAR(100), item_names TEXT, " +
                "item_category VARCHAR(50), created_at DATETIME");
            jdbcTemplate.update("DELETE FROM sys_care_level_item WHERE level_id = ?", id);
            jdbcTemplate.update("DELETE FROM sys_care_level WHERE level_id = ?", id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 护理等级-配置护理项目 ====================

    @GetMapping("/sys-care-level-item/list")
    public BaseResponse<?> listCareLevelItems(@RequestParam Long levelId) {
        try {
            ensureTable("sys_care_level_item",
                "item_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "level_id BIGINT, service_id BIGINT, " +
                "service_name VARCHAR(100), item_names TEXT, " +
                "item_category VARCHAR(50), created_at DATETIME");
            List<Map<String, Object>> records = jdbcTemplate.queryForList(
                "SELECT * FROM sys_care_level_item WHERE level_id = ? ORDER BY item_id", levelId);
            for (Map<String, Object> r : records) { r.put("itemId", toLong(r.get("item_id"))); }
            return BaseResponse.success(records);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/sys-care-level-item")
    public BaseResponse<?> saveCareLevelItem(@RequestBody Map<String, Object> body) {
        try {
            ensureTable("sys_care_level_item",
                "item_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "level_id BIGINT, service_id BIGINT, " +
                "service_name VARCHAR(100), item_names TEXT, " +
                "item_category VARCHAR(50), created_at DATETIME");
            jdbcTemplate.update(
                "INSERT INTO sys_care_level_item (level_id, service_id, service_name, item_names, item_category, created_at) VALUES (?, ?, ?, ?, ?, NOW())",
                toLong(body.get("levelId")), toLong(body.get("serviceId")),
                toStr(body.get("serviceName")), toStr(body.get("itemNames")),
                toStr(body.get("itemCategory")));
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @PutMapping("/sys-care-level-item/{id}")
    public BaseResponse<?> updateCareLevelItem(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            jdbcTemplate.update(
                "UPDATE sys_care_level_item SET service_id = ?, service_name = ?, item_names = ?, item_category = ? WHERE item_id = ?",
                toLong(body.get("serviceId")), toStr(body.get("serviceName")),
                toStr(body.get("itemNames")), toStr(body.get("itemCategory")), id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/sys-care-level-item/{id}")
    public BaseResponse<?> deleteCareLevelItem(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM sys_care_level_item WHERE item_id = ?", id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/sys-care-level-item/by-level/{levelId}")
    public BaseResponse<?> deleteCareLevelItemsByLevel(@PathVariable Long levelId) {
        try {
            jdbcTemplate.update("DELETE FROM sys_care_level_item WHERE level_id = ?", levelId);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 护理项目管理 ====================

    @GetMapping("/care-item/list")
    public BaseResponse<?> listCareItems(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword
    ) {
        try {
            ensureTable("sys_care_item",
                "item_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "item_name VARCHAR(100) NOT NULL, " +
                "task_type VARCHAR(50), " +
                "execution_freq INT DEFAULT 1, " +
                "description TEXT, " +
                "creator_name VARCHAR(50), created_at DATETIME");

            StringBuilder sql = new StringBuilder("SELECT * FROM sys_care_item WHERE 1=1 ");
            List<Object> params = new ArrayList<>();
            if (toStr(keyword) != null) { sql.append(" AND (item_name LIKE ? OR description LIKE ?)"); params.add("%" + keyword + "%"); params.add("%" + keyword + "%"); }

            Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM (" + sql.toString() + ") t", Integer.class, params.toArray());
            sql.append(" ORDER BY item_id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            for (Map<String, Object> r : records) { r.put("itemId", toLong(r.get("item_id"))); }

            Map<String, Object> data = new HashMap<>();
            data.put("records", records);
            data.put("total", total);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/care-item")
    public BaseResponse<?> saveCareItem(@RequestBody Map<String, Object> body) {
        try {
            ensureTable("sys_care_item",
                "item_id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "item_name VARCHAR(100) NOT NULL, " +
                "task_type VARCHAR(50), execution_freq INT DEFAULT 1, " +
                "description TEXT, creator_name VARCHAR(50), created_at DATETIME");
            jdbcTemplate.update(
                "INSERT INTO sys_care_item (item_name, task_type, execution_freq, description, creator_name, created_at) VALUES (?, ?, ?, ?, ?, NOW())",
                toStr(body.get("itemName")), toStr(body.get("taskType")),
                toInt(body.get("executionFreq")), toStr(body.get("description")),
                toStr(body.get("creatorName")));
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "添加失败: " + e.getMessage());
        }
    }

    @PutMapping("/care-item/{id}")
    public BaseResponse<?> updateCareItem(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            jdbcTemplate.update(
                "UPDATE sys_care_item SET item_name = ?, task_type = ?, execution_freq = ?, description = ? WHERE item_id = ?",
                toStr(body.get("itemName")), toStr(body.get("taskType")),
                toInt(body.get("executionFreq")), toStr(body.get("description")), id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/care-item/{id}")
    public BaseResponse<?> deleteCareItem(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM sys_care_item_service WHERE item_id = ?", id);
            jdbcTemplate.update("DELETE FROM sys_care_item WHERE item_id = ?", id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 护理项目-配置服务 ====================

    @GetMapping("/care-item-service/list")
    public BaseResponse<?> listCareItemServices(@RequestParam Long itemId) {
        try {
            ensureTable("sys_care_item_service",
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "item_id BIGINT, level_id BIGINT, service_id BIGINT, " +
                "service_name VARCHAR(100), created_at DATETIME");

            List<Map<String, Object>> records = jdbcTemplate.queryForList(
                "SELECT * FROM sys_care_item_service WHERE item_id = ? ORDER BY level_id, id", itemId);

            // 按护理等级分组
            List<Map<String, Object>> levels = jdbcTemplate.queryForList("SELECT level_id, level_name FROM sys_care_level ORDER BY level_id");
            Map<String, Object> data = new HashMap<>();
            data.put("records", records);
            data.put("levels", levels);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/care-item-service")
    public BaseResponse<?> saveCareItemService(@RequestBody Map<String, Object> body) {
        try {
            ensureTable("sys_care_item_service",
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "item_id BIGINT, level_id BIGINT, service_id BIGINT, " +
                "service_name VARCHAR(100), created_at DATETIME");
            jdbcTemplate.update(
                "INSERT INTO sys_care_item_service (item_id, level_id, service_id, service_name, created_at) VALUES (?, ?, ?, ?, NOW())",
                toLong(body.get("itemId")), toLong(body.get("levelId")),
                toLong(body.get("serviceId")), toStr(body.get("serviceName")));
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "添加失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/care-item-service/{id}")
    public BaseResponse<?> deleteCareItemService(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM sys_care_item_service WHERE id = ?", id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/care-item-service/by-item-level")
    public BaseResponse<?> deleteCareItemServiceByItemLevel(
            @RequestParam Long itemId, @RequestParam Long levelId) {
        try {
            jdbcTemplate.update("DELETE FROM sys_care_item_service WHERE item_id = ? AND level_id = ?", itemId, levelId);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 表单组件管理 ====================

    private void ensureFormTables() {
        ensureTable("sys_form", "CREATE TABLE IF NOT EXISTS sys_form (" +
                "form_id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "form_name VARCHAR(200) NOT NULL," +
                "related_objects TEXT," +
                "creator_name VARCHAR(50)," +
                "created_at DATETIME" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        ensureTable("sys_form_question", "CREATE TABLE IF NOT EXISTS sys_form_question (" +
                "question_id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "form_id BIGINT NOT NULL," +
                "question_type VARCHAR(50) NOT NULL," +
                "title VARCHAR(500)," +
                "description TEXT," +
                "required TINYINT DEFAULT 0," +
                "sort_order INT DEFAULT 0," +
                "config JSON," +
                "created_at DATETIME" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        ensureTable("sys_form_option", "CREATE TABLE IF NOT EXISTS sys_form_option (" +
                "option_id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "question_id BIGINT NOT NULL," +
                "option_text VARCHAR(200)," +
                "option_value VARCHAR(200)," +
                "score INT DEFAULT 0," +
                "no_score TINYINT DEFAULT 0," +
                "is_other TINYINT DEFAULT 0," +
                "row_label VARCHAR(200)," +
                "sort_order INT DEFAULT 0" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
    }

    // ---- 表单 CRUD ----

    @GetMapping("/form/list")
    public BaseResponse<?> listForms(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) String formName) {
        ensureFormTables();
        try {
            StringBuilder sql = new StringBuilder("SELECT f.*, COUNT(q.question_id) AS question_count FROM sys_form f LEFT JOIN sys_form_question q ON f.form_id = q.form_id WHERE 1=1 ");
            List<Object> params = new ArrayList<>();
            if (formName != null && !formName.trim().isEmpty()) {
                sql.append("AND f.form_name LIKE ? ");
                params.add("%" + formName.trim() + "%");
            }
            sql.append("GROUP BY f.form_id ORDER BY f.form_id DESC LIMIT ? OFFSET ?");
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            Long total = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM sys_form" + (formName != null && !formName.trim().isEmpty() ? " WHERE form_name LIKE '%" + formName.trim() + "%'" : ""), Long.class);

            Map<String, Object> data = new HashMap<>();
            data.put("records", records);
            data.put("total", total);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/form")
    public BaseResponse<?> saveForm(@RequestBody Map<String, Object> body) {
        ensureFormTables();
        try {
            String relatedObjects = body.get("relatedObjects") instanceof List
                    ? toJson(body.get("relatedObjects")) : toStr(body.get("relatedObjects"));
            jdbcTemplate.update(
                    "INSERT INTO sys_form (form_name, related_objects, creator_name, created_at) VALUES (?, ?, ?, NOW())",
                    toStr(body.get("formName")), relatedObjects, toStr(body.get("creatorName")));
            Long id = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
            Map<String, Object> data = new HashMap<>();
            data.put("formId", id);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @PutMapping("/form/{id}")
    public BaseResponse<?> updateForm(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String relatedObjects = body.get("relatedObjects") instanceof List
                    ? toJson(body.get("relatedObjects")) : toStr(body.get("relatedObjects"));
            jdbcTemplate.update(
                    "UPDATE sys_form SET form_name = ?, related_objects = ? WHERE form_id = ?",
                    toStr(body.get("formName")), relatedObjects, id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/form/{id}")
    public BaseResponse<?> deleteForm(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM sys_form_option WHERE question_id IN (SELECT question_id FROM sys_form_question WHERE form_id = ?)", id);
            jdbcTemplate.update("DELETE FROM sys_form_question WHERE form_id = ?", id);
            jdbcTemplate.update("DELETE FROM sys_form WHERE form_id = ?", id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ---- 题目 CRUD ----

    @GetMapping("/form-question/list")
    public BaseResponse<?> listQuestions(@RequestParam Long formId) {
        ensureFormTables();
        try {
            List<Map<String, Object>> records = jdbcTemplate.queryForList(
                    "SELECT * FROM sys_form_question WHERE form_id = ? ORDER BY sort_order ASC, question_id ASC", formId);
            Map<String, Object> data = new HashMap<>();
            data.put("records", records);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/form-question")
    public BaseResponse<?> saveQuestion(@RequestBody Map<String, Object> body) {
        ensureFormTables();
        try {
            String configJson = body.get("config") instanceof String
                    ? toStr(body.get("config")) : toJson(body.get("config"));
            jdbcTemplate.update(
                    "INSERT INTO sys_form_question (form_id, question_type, title, description, required, sort_order, config, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, NOW())",
                    toLong(body.get("formId")), toStr(body.get("questionType")),
                    toStr(body.get("title")), toStr(body.get("description")),
                    toInt(body.get("required")), toInt(body.get("sortOrder")), configJson);
            Long id = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
            Map<String, Object> data = new HashMap<>();
            data.put("questionId", id);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @PutMapping("/form-question/{id}")
    public BaseResponse<?> updateQuestion(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String configJson = body.get("config") instanceof String
                    ? toStr(body.get("config")) : toJson(body.get("config"));
            jdbcTemplate.update(
                    "UPDATE sys_form_question SET title = ?, description = ?, required = ?, sort_order = ?, config = ? WHERE question_id = ?",
                    toStr(body.get("title")), toStr(body.get("description")),
                    toInt(body.get("required")), toInt(body.get("sortOrder")), configJson, id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/form-question/{id}")
    public BaseResponse<?> deleteQuestion(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM sys_form_option WHERE question_id = ?", id);
            jdbcTemplate.update("DELETE FROM sys_form_question WHERE question_id = ?", id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ---- 选项 CRUD ----

    @GetMapping("/form-option/list")
    public BaseResponse<?> listOptions(@RequestParam Long questionId) {
        try {
            List<Map<String, Object>> records = jdbcTemplate.queryForList(
                    "SELECT * FROM sys_form_option WHERE question_id = ? ORDER BY sort_order ASC, option_id ASC", questionId);
            Map<String, Object> data = new HashMap<>();
            data.put("records", records);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/form-option/batch")
    public BaseResponse<?> saveOptionsBatch(@RequestBody Map<String, Object> body) {
        try {
            Long questionId = toLong(body.get("questionId"));
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> options = (List<Map<String, Object>>) body.get("options");
            // 先删旧选项再批量插入
            jdbcTemplate.update("DELETE FROM sys_form_option WHERE question_id = ?", questionId);
            for (int i = 0; i < options.size(); i++) {
                Map<String, Object> opt = options.get(i);
                jdbcTemplate.update(
                        "INSERT INTO sys_form_option (question_id, option_text, option_value, score, no_score, is_other, row_label, sort_order) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        questionId, toStr(opt.get("optionText")), toStr(opt.get("optionValue")),
                        toInt(opt.get("score")), toInt(opt.get("noScore")), toInt(opt.get("isOther")),
                        toStr(opt.get("rowLabel")), i);
            }
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/form-option/{id}")
    public BaseResponse<?> deleteOption(@PathVariable Long id) {
        try {
            jdbcTemplate.update("DELETE FROM sys_form_option WHERE option_id = ?", id);
            return BaseResponse.success(null);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ====================== 护士测量记录 ======================

    @GetMapping("/nurse-measure/blood-pressure/list")
    public BaseResponse<PageResponse<Map<String, Object>>> listBloodPressure(@RequestParam Long orgId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String bedNo,
            PageRequest page) {
        ensureTable("nurse_blood_pressure", "CREATE TABLE IF NOT EXISTS nurse_blood_pressure (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  org_id BIGINT NOT NULL,\n" +
                "  elderly_id BIGINT NOT NULL,\n" +
                "  elderly_name VARCHAR(50),\n" +
                "  bed_no VARCHAR(50),\n" +
                "  record_date DATE,\n" +
                "  systolic INT DEFAULT 0,\n" +
                "  diastolic INT DEFAULT 0,\n" +
                "  pulse_rate INT DEFAULT 0,\n" +
                "  operator_name VARCHAR(50),\n" +
                "  create_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        StringBuilder sql = new StringBuilder("SELECT id, org_id AS orgId, elderly_id AS elderlyId, elderly_name AS elderlyName, bed_no AS bedNo, record_date AS recordDate, systolic, diastolic, pulse_rate AS pulseRate, operator_name AS operatorName, create_time AS createTime FROM nurse_blood_pressure WHERE org_id = ?");
        List<Object> args = new ArrayList<>();
        args.add(orgId);
        if (keyword != null && !keyword.isEmpty()) { sql.append(" AND (elderly_name LIKE ? OR bed_no LIKE ?)"); args.add("%" + keyword + "%"); args.add("%" + keyword + "%"); }
        if (bedNo != null && !bedNo.isEmpty()) { sql.append(" AND bed_no = ?"); args.add(bedNo); }
        sql.append(" ORDER BY id DESC");
        long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM (" + sql.toString() + ") t", Long.class, args.toArray());
        sql.append(" LIMIT ?, ?");
        args.add((long)(page.getPageNum() - 1) * page.getPageSize());
        args.add((long)page.getPageSize());
        List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), args.toArray());
        PageResponse<Map<String, Object>> pageResp = new PageResponse<>();
        pageResp.setTotal(total);
        pageResp.setCurrent((long) page.getPageNum());
        pageResp.setSize((long) page.getPageSize());
        pageResp.setPages((total + page.getPageSize() - 1) / page.getPageSize());
        pageResp.setRecords(records);
        return BaseResponse.success(pageResp);
    }

    @PostMapping("/nurse-measure/blood-pressure")
    public BaseResponse<Long> saveBloodPressure(@RequestBody Map<String, Object> body) {
        ensureTable("nurse_blood_pressure", "CREATE TABLE IF NOT EXISTS nurse_blood_pressure (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  org_id BIGINT NOT NULL,\n" +
                "  elderly_id BIGINT NOT NULL,\n" +
                "  elderly_name VARCHAR(50),\n" +
                "  bed_no VARCHAR(50),\n" +
                "  record_date DATE,\n" +
                "  systolic INT DEFAULT 0,\n" +
                "  diastolic INT DEFAULT 0,\n" +
                "  pulse_rate INT DEFAULT 0,\n" +
                "  operator_name VARCHAR(50),\n" +
                "  create_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        jdbcTemplate.update("INSERT INTO nurse_blood_pressure (org_id,elderly_id,elderly_name,bed_no,record_date,systolic,diastolic,pulse_rate,operator_name) VALUES (?,?,?,?,?,?,?,?,?)",
                body.get("orgId"), body.get("elderlyId"), body.get("elderlyName"), body.get("bedNo"),
                body.get("recordDate"), body.get("systolic"), body.get("diastolic"), body.get("pulseRate"), body.get("operatorName"));
        return BaseResponse.success(jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class));
    }

    @GetMapping("/nurse-measure/blood-sugar/list")
    public BaseResponse<PageResponse<Map<String, Object>>> listBloodSugar(@RequestParam Long orgId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String bedNo,
            PageRequest page) {
        ensureTable("nurse_blood_sugar", "CREATE TABLE IF NOT EXISTS nurse_blood_sugar (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  org_id BIGINT NOT NULL,\n" +
                "  elderly_id BIGINT NOT NULL,\n" +
                "  elderly_name VARCHAR(50),\n" +
                "  bed_no VARCHAR(50),\n" +
                "  record_date DATE,\n" +
                "  blood_sugar_value DECIMAL(5,1),\n" +
                "  measure_type VARCHAR(20) DEFAULT '空腹',\n" +
                "  operator_name VARCHAR(50),\n" +
                "  create_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        StringBuilder sql = new StringBuilder("SELECT id, org_id AS orgId, elderly_id AS elderlyId, elderly_name AS elderlyName, bed_no AS bedNo, record_date AS recordDate, blood_sugar_value AS bloodSugarValue, measure_type AS measureType, operator_name AS operatorName, create_time AS createTime FROM nurse_blood_sugar WHERE org_id = ?");
        List<Object> args = new ArrayList<>(); args.add(orgId);
        if (keyword != null && !keyword.isEmpty()) { sql.append(" AND (elderly_name LIKE ? OR bed_no LIKE ?)"); args.add("%" + keyword + "%"); args.add("%" + keyword + "%"); }
        if (bedNo != null && !bedNo.isEmpty()) { sql.append(" AND bed_no = ?"); args.add(bedNo); }
        sql.append(" ORDER BY id DESC");
        long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM (" + sql.toString() + ") t", Long.class, args.toArray());
        sql.append(" LIMIT ?, ?");
        args.add((long)(page.getPageNum() - 1) * page.getPageSize()); args.add((long)page.getPageSize());
        List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), args.toArray());
        PageResponse<Map<String, Object>> pageResp = new PageResponse<>();
        pageResp.setTotal(total);
        pageResp.setCurrent((long) page.getPageNum());
        pageResp.setSize((long) page.getPageSize());
        pageResp.setPages((total + page.getPageSize() - 1) / page.getPageSize());
        pageResp.setRecords(records);
        return BaseResponse.success(pageResp);
    }

    @PostMapping("/nurse-measure/blood-sugar")
    public BaseResponse<Long> saveBloodSugar(@RequestBody Map<String, Object> body) {
        ensureTable("nurse_blood_sugar", "CREATE TABLE IF NOT EXISTS nurse_blood_sugar (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  org_id BIGINT NOT NULL,\n" +
                "  elderly_id BIGINT NOT NULL,\n" +
                "  elderly_name VARCHAR(50),\n" +
                "  bed_no VARCHAR(50),\n" +
                "  record_date DATE,\n" +
                "  blood_sugar_value DECIMAL(5,1),\n" +
                "  measure_type VARCHAR(20) DEFAULT '空腹',\n" +
                "  operator_name VARCHAR(50),\n" +
                "  create_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        jdbcTemplate.update("INSERT INTO nurse_blood_sugar (org_id,elderly_id,elderly_name,bed_no,record_date,blood_sugar_value,measure_type,operator_name) VALUES (?,?,?,?,?,?,?,?)",
                body.get("orgId"), body.get("elderlyId"), body.get("elderlyName"), body.get("bedNo"),
                body.get("recordDate"), body.get("bloodSugarValue"), body.getOrDefault("measureType","空腹"), body.get("operatorName"));
        return BaseResponse.success(jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class));
    }

    @GetMapping("/nurse-measure/body-temperature/list")
    public BaseResponse<PageResponse<Map<String, Object>>> listBodyTemperature(@RequestParam Long orgId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String bedNo,
            PageRequest page) {
        ensureTable("nurse_body_temperature", "CREATE TABLE IF NOT EXISTS nurse_body_temperature (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  org_id BIGINT NOT NULL,\n" +
                "  elderly_id BIGINT NOT NULL,\n" +
                "  elderly_name VARCHAR(50),\n" +
                "  bed_no VARCHAR(50),\n" +
                "  record_date DATE,\n" +
                "  body_temperature DECIMAL(3,1),\n" +
                "  operator_name VARCHAR(50),\n" +
                "  create_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        StringBuilder sql = new StringBuilder("SELECT id, org_id AS orgId, elderly_id AS elderlyId, elderly_name AS elderlyName, bed_no AS bedNo, record_date AS recordDate, body_temperature AS bodyTemperature, operator_name AS operatorName, create_time AS createTime FROM nurse_body_temperature WHERE org_id = ?");
        List<Object> args = new ArrayList<>(); args.add(orgId);
        if (keyword != null && !keyword.isEmpty()) { sql.append(" AND (elderly_name LIKE ? OR bed_no LIKE ?)"); args.add("%" + keyword + "%"); args.add("%" + keyword + "%"); }
        if (bedNo != null && !bedNo.isEmpty()) { sql.append(" AND bed_no = ?"); args.add(bedNo); }
        sql.append(" ORDER BY id DESC");
        long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM (" + sql.toString() + ") t", Long.class, args.toArray());
        sql.append(" LIMIT ?, ?");
        args.add((long)(page.getPageNum() - 1) * page.getPageSize()); args.add((long)page.getPageSize());
        List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), args.toArray());
        PageResponse<Map<String, Object>> pageResp = new PageResponse<>();
        pageResp.setTotal(total);
        pageResp.setCurrent((long) page.getPageNum());
        pageResp.setSize((long) page.getPageSize());
        pageResp.setPages((total + page.getPageSize() - 1) / page.getPageSize());
        pageResp.setRecords(records);
        return BaseResponse.success(pageResp);
    }

    @PostMapping("/nurse-measure/body-temperature")
    public BaseResponse<Long> saveBodyTemperature(@RequestBody Map<String, Object> body) {
        ensureTable("nurse_body_temperature", "CREATE TABLE IF NOT EXISTS nurse_body_temperature (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  org_id BIGINT NOT NULL,\n" +
                "  elderly_id BIGINT NOT NULL,\n" +
                "  elderly_name VARCHAR(50),\n" +
                "  bed_no VARCHAR(50),\n" +
                "  record_date DATE,\n" +
                "  body_temperature DECIMAL(3,1),\n" +
                "  operator_name VARCHAR(50),\n" +
                "  create_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        jdbcTemplate.update("INSERT INTO nurse_body_temperature (org_id,elderly_id,elderly_name,bed_no,record_date,body_temperature,operator_name) VALUES (?,?,?,?,?,?,?)",
                body.get("orgId"), body.get("elderlyId"), body.get("elderlyName"), body.get("bedNo"),
                body.get("recordDate"), body.get("bodyTemperature"), body.get("operatorName"));
        return BaseResponse.success(jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class));
    }

    /**
     * 护士测量联合列表（APP端用，3表UNION）
     */
    @GetMapping("/nurse-measure/list")
    public BaseResponse<List<Map<String, Object>>> nurseMeasureList() {
        try {
            String sql =
                "SELECT id, '血压测量' AS measureType, elderly_name AS elderlyName, " +
                "bed_no AS bedNo, record_date AS recordDate, operator_name AS operatorName, " +
                "CONCAT(systolic,'/',diastolic) AS measureValue, create_time AS createTime " +
                "FROM nurse_blood_pressure WHERE org_id=1 " +
                "UNION ALL " +
                "SELECT id, '血糖测量' AS measureType, elderly_name AS elderlyName, " +
                "bed_no AS bedNo, record_date AS recordDate, operator_name AS operatorName, " +
                "CAST(blood_sugar_value AS CHAR) AS measureValue, create_time AS createTime " +
                "FROM nurse_blood_sugar WHERE org_id=1 " +
                "UNION ALL " +
                "SELECT id, '体温测量' AS measureType, elderly_name AS elderlyName, " +
                "bed_no AS bedNo, record_date AS recordDate, operator_name AS operatorName, " +
                "CAST(body_temperature AS CHAR) AS measureValue, create_time AS createTime " +
                "FROM nurse_body_temperature WHERE org_id=1 " +
                "ORDER BY createTime DESC";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询测量记录失败: " + e.getMessage());
        }
    }

    // ==================== 护理等级评估 ====================

    /**
     * 评估列表 — 在院老人+护理等级
     * tab: all=全部, pending=待评估(无等级), done=已评估(有等级)
     */
    @GetMapping("/assessment/list")
    public BaseResponse<List<Map<String, Object>>> assessmentList(
            @RequestParam(defaultValue = "all") String tab,
            @RequestParam(required = false) String keyword) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT e.elderly_id AS elderlyId, e.elderly_name AS elderlyName, " +
                "e.gender, e.birthday, e.id_card AS idCard, e.phone, " +
                "e.marital_status AS maritalStatus, e.medical_history AS medicalHistory, " +
                "e.allergy_info AS allergyInfo, e.profile_photo AS avatarUrl, " +
                "e.care_level_id AS careLevelId, cl.level_name AS careLevelName, " +
                "fb.floor_no AS floorNo, fb.bed_no AS bedNo " +
                "FROM res_elderly e " +
                "LEFT JOIN fac_bed fb ON e.bed_id = fb.bed_id " +
                "LEFT JOIN sys_care_level cl ON e.care_level_id = cl.level_id " +
                "WHERE e.status = 1 AND e.bed_id IS NOT NULL");
            List<Object> params = new ArrayList<>();
            if ("pending".equals(tab)) {
                sql.append(" AND (e.care_level_id IS NULL OR e.care_level_id = 0)");
            } else if ("done".equals(tab)) {
                sql.append(" AND e.care_level_id IS NOT NULL AND e.care_level_id > 0");
            }
            if (keyword != null && !keyword.isEmpty()) {
                sql.append(" AND e.elderly_name LIKE ?");
                params.add("%" + keyword + "%");
            }
            sql.append(" ORDER BY e.elderly_name");
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询评估列表失败: " + e.getMessage());
        }
    }

    /**
     * 评估详情 — 老人基本信息 + 健康信息 + 家属信息
     */
    @GetMapping("/assessment/detail")
    public BaseResponse<Map<String, Object>> assessmentDetail(@RequestParam Long elderlyId) {
        try {
            Map<String, Object> data = new HashMap<>();

            // 1. 基本信息
            Map<String, Object> basic = jdbcTemplate.queryForMap(
                "SELECT e.elderly_id AS elderlyId, e.elderly_name AS elderlyName, " +
                "e.gender, e.birthday, e.id_card AS idCard, e.phone, " +
                "e.marital_status AS maritalStatus, e.address_before AS originPlace, " +
                "e.household_address AS householdAddress, " +
                "e.nation AS nation, e.political_status AS politicalStatus, " +
                "e.social_security_no AS socialSecurityNo, " +
                "e.education_level AS educationLevel, e.highest_degree AS highestDegree, " +
                "e.medical_history AS medicalHistory, e.allergy_info AS allergyInfo, " +
                "e.profile_photo AS avatarUrl, e.care_level_id AS careLevelId, " +
                "cl.level_name AS careLevelName, " +
                "fb.floor_no AS floorNo, fb.bed_no AS bedNo " +
                "FROM res_elderly e " +
                "LEFT JOIN fac_bed fb ON e.bed_id = fb.bed_id " +
                "LEFT JOIN sys_care_level cl ON e.care_level_id = cl.level_id " +
                "WHERE e.elderly_id = ?", elderlyId);
            data.put("basic", basic);

            // 2. 健康记录
            List<Map<String, Object>> healthRecords = jdbcTemplate.queryForList(
                "SELECT record_type AS recordType, record_value AS recordValue, " +
                "record_unit AS recordUnit, record_time AS recordTime, is_abnormal AS isAbnormal, abnormal_remark AS abnormalRemark " +
                "FROM res_health_record WHERE elderly_id = ? ORDER BY record_time DESC LIMIT 20", elderlyId);
            data.put("healthRecords", healthRecords);

            // 3. 家属联系人
            List<Map<String, Object>> contacts = jdbcTemplate.queryForList(
                "SELECT family_name AS familyName, relationship, phone, id_card AS idCard, address, gender " +
                "FROM res_family_contact WHERE elderly_id = ? ORDER BY is_guardian DESC, contact_id", elderlyId);
            data.put("contacts", contacts);

            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询评估详情失败: " + e.getMessage());
        }
    }

    /**
     * 保存护理等级
     */
    @PostMapping("/assessment/save-level")
    public BaseResponse<Boolean> saveAssessmentLevel(@RequestBody Map<String, Object> body) {
        try {
            Long elderlyId = Long.valueOf(body.get("elderlyId").toString());
            String levelName = (String) body.get("levelName");
            String operatorName = (String) body.getOrDefault("operatorName", "");

            // 查 level_id
            Integer levelId = null;
            try {
                levelId = jdbcTemplate.queryForObject(
                    "SELECT level_id FROM sys_care_level WHERE level_name = ?", Integer.class, levelName);
            } catch (Exception ignored) {}

            if (levelId == null) {
                return BaseResponse.error(400, "无效的护理等级: " + levelName);
            }

            // 更新老人护理等级
            jdbcTemplate.update(
                "UPDATE res_elderly SET care_level_id = ?, updated_at = NOW() WHERE elderly_id = ?",
                levelId, elderlyId);

            // 记录变更
            String elderlyName = jdbcTemplate.queryForObject(
                "SELECT elderly_name FROM res_elderly WHERE elderly_id = ?", String.class, elderlyId);
            String oldLevel = "";
            try {
                oldLevel = jdbcTemplate.queryForObject(
                    "SELECT COALESCE(cl.level_name,'') FROM res_elderly e LEFT JOIN sys_care_level cl ON e.care_level_id = cl.level_id WHERE e.elderly_id = ? AND 1=0",
                    String.class, elderlyId);
            } catch (Exception ignored) {}

            jdbcTemplate.update(
                "INSERT INTO res_care_level_change (elderly_id, elderly_name, old_level, new_level, status, reviewer, created_at) VALUES (?, ?, ?, ?, 'APPROVED', ?, NOW())",
                elderlyId, elderlyName, oldLevel, levelName, operatorName);

            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存护理等级失败: " + e.getMessage());
        }
    }

    // ==================== 采购申请 ====================

    private void ensureProcurementTables() {
        ensureTable("inst_procurement", "CREATE TABLE IF NOT EXISTS inst_procurement (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  org_id BIGINT NOT NULL,\n" +
                "  applicant_name VARCHAR(50),\n" +
                "  item_count INT DEFAULT 0,\n" +
                "  total_cost DECIMAL(12,2) DEFAULT 0.00,\n" +
                "  status VARCHAR(20) DEFAULT 'DRAFT',\n" +
                "  expected_date DATE,\n" +
                "  remark VARCHAR(500),\n" +
                "  create_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        ensureTable("inst_procurement_item", "CREATE TABLE IF NOT EXISTS inst_procurement_item (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  procurement_id BIGINT NOT NULL,\n" +
                "  item_name VARCHAR(100) NOT NULL,\n" +
                "  unit VARCHAR(20),\n" +
                "  supplier_name VARCHAR(100),\n" +
                "  wholesale_price DECIMAL(10,2) DEFAULT 0.00,\n" +
                "  retail_price DECIMAL(10,2) DEFAULT 0.00,\n" +
                "  purchase_price DECIMAL(10,2) DEFAULT 0.00,\n" +
                "  purchase_quantity DECIMAL(10,2) DEFAULT 0.00,\n" +
                "  actual_quantity DECIMAL(10,2) DEFAULT 0.00\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
    }

    @GetMapping("/procurement/list")
    public BaseResponse<PageResponse<Map<String, Object>>> listProcurement(@RequestParam Long orgId,
            @RequestParam(required = false) String status,
            PageRequest page) {
        ensureProcurementTables();
        StringBuilder sql = new StringBuilder("SELECT id, org_id AS orgId, applicant_name AS applicantName, item_count AS itemCount, total_cost AS totalCost, status, expected_date AS expectedDate, remark, create_time AS createTime FROM inst_procurement WHERE org_id = ?");
        List<Object> args = new ArrayList<>(); args.add(orgId);
        if (status != null && !status.isEmpty()) { sql.append(" AND status = ?"); args.add(status); }
        sql.append(" ORDER BY id DESC");
        long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM (" + sql.toString() + ") t", Long.class, args.toArray());
        sql.append(" LIMIT ?, ?");
        args.add((long)(page.getPageNum() - 1) * page.getPageSize());
        args.add((long)page.getPageSize());
        List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), args.toArray());
        PageResponse<Map<String, Object>> pageResp = new PageResponse<>();
        pageResp.setTotal(total); pageResp.setCurrent((long) page.getPageNum()); pageResp.setSize((long) page.getPageSize());
        pageResp.setPages((total + page.getPageSize() - 1) / page.getPageSize()); pageResp.setRecords(records);
        return BaseResponse.success(pageResp);
    }

    @GetMapping("/procurement/{id}")
    public BaseResponse<Map<String, Object>> getProcurementDetail(@PathVariable Long id) {
        ensureProcurementTables();
        Map<String, Object> main = jdbcTemplate.queryForMap("SELECT id, org_id AS orgId, applicant_name AS applicantName, item_count AS itemCount, total_cost AS totalCost, status, expected_date AS expectedDate, remark, create_time AS createTime FROM inst_procurement WHERE id = ?", id);
        List<Map<String, Object>> items = jdbcTemplate.queryForList(
                "SELECT id, item_name AS itemName, unit, supplier_name AS supplierName, wholesale_price AS wholesalePrice, retail_price AS retailPrice, purchase_price AS purchasePrice, purchase_quantity AS purchaseQuantity, actual_quantity AS actualQuantity FROM inst_procurement_item WHERE procurement_id = ? ORDER BY id", id);
        main.put("items", items);
        return BaseResponse.success(main);
    }

    @PostMapping("/procurement")
    public BaseResponse<Long> createProcurement(@RequestBody Map<String, Object> body) {
        ensureProcurementTables();
        Object expectedDate = body.get("expectedDate");
        if (expectedDate != null && "".equals(expectedDate.toString())) expectedDate = null;
        jdbcTemplate.update("INSERT INTO inst_procurement (org_id, applicant_name, item_count, total_cost, status, expected_date, remark) VALUES (?,?,?,?,?,?,?)",
                body.get("orgId"), body.get("applicantName"), body.get("itemCount"), body.get("totalCost"),
                body.getOrDefault("status", "DRAFT"), expectedDate, body.get("remark"));
        Long pid = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        // 插入明细
        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
        if (items != null) { for (Map<String, Object> item : items) {
            jdbcTemplate.update("INSERT INTO inst_procurement_item (procurement_id, item_name, unit, supplier_name, wholesale_price, retail_price, purchase_price, purchase_quantity) VALUES (?,?,?,?,?,?,?,?)",
                    pid, item.get("itemName"), item.get("unit"), item.get("supplierName"),
                    item.get("wholesalePrice"), item.get("retailPrice"), item.get("purchasePrice"), item.get("purchaseQuantity"));
        }}
        return BaseResponse.success(pid);
    }

    @PutMapping("/procurement/{id}")
    public BaseResponse<Void> updateProcurement(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        ensureProcurementTables();
        Object expectedDate = body.get("expectedDate");
        if (expectedDate != null && "".equals(expectedDate.toString())) expectedDate = null;
        jdbcTemplate.update("UPDATE inst_procurement SET applicant_name=?, item_count=?, total_cost=?, status=?, expected_date=?, remark=? WHERE id=?",
                body.get("applicantName"), body.get("itemCount"), body.get("totalCost"),
                body.getOrDefault("status", "DRAFT"), expectedDate, body.get("remark"), id);
        // 删旧明细重新插入
        jdbcTemplate.update("DELETE FROM inst_procurement_item WHERE procurement_id = ?", id);
        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
        if (items != null) { for (Map<String, Object> item : items) {
            jdbcTemplate.update("INSERT INTO inst_procurement_item (procurement_id, item_name, unit, supplier_name, wholesale_price, retail_price, purchase_price, purchase_quantity) VALUES (?,?,?,?,?,?,?,?)",
                    id, item.get("itemName"), item.get("unit"), item.get("supplierName"),
                    item.get("wholesalePrice"), item.get("retailPrice"), item.get("purchasePrice"), item.get("purchaseQuantity"));
        }}
        return BaseResponse.success(null);
    }

    @DeleteMapping("/procurement/{id}")
    public BaseResponse<Void> deleteProcurement(@PathVariable Long id) {
        ensureProcurementTables();
        jdbcTemplate.update("DELETE FROM inst_procurement_item WHERE procurement_id = ?", id);
        jdbcTemplate.update("DELETE FROM inst_procurement WHERE id = ?", id);
        return BaseResponse.success(null);
    }

    @PutMapping("/procurement/{id}/submit")
    public BaseResponse<Void> submitProcurement(@PathVariable Long id) {
        ensureProcurementTables();
        jdbcTemplate.update("UPDATE inst_procurement SET status='PENDING' WHERE id=?", id);
        return BaseResponse.success(null);
    }

    @PutMapping("/procurement/{id}/withdraw")
    public BaseResponse<Void> withdrawProcurement(@PathVariable Long id) {
        ensureProcurementTables();
        jdbcTemplate.update("UPDATE inst_procurement SET status='DRAFT' WHERE id=?", id);
        return BaseResponse.success(null);
    }

    @PutMapping("/procurement/{id}/ship")
    public BaseResponse<Void> shipProcurement(@PathVariable Long id) {
        ensureProcurementTables();
        jdbcTemplate.update("UPDATE inst_procurement SET status='SHIPPED' WHERE id=?", id);
        return BaseResponse.success(null);
    }

    @PutMapping("/procurement/{id}/receive")
    public BaseResponse<Void> receiveProcurement(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        ensureProcurementTables();
        // 更新实际到货数量
        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
        if (items != null) { for (Map<String, Object> item : items) {
            if (item.get("itemId") != null) {
                Object aq = item.get("actualQuantity");
                // 空串/null 转为 null（数据库 DEFAULT 0.00）
                if (aq == null || "".equals(aq.toString().trim())) aq = null;
                jdbcTemplate.update("UPDATE inst_procurement_item SET actual_quantity=? WHERE id=?",
                        aq, item.get("itemId"));
            }
        }}
        jdbcTemplate.update("UPDATE inst_procurement SET status='RECEIVED' WHERE id=?", id);
        return BaseResponse.success(null);
    }

    @GetMapping("/ingredient/options")
    public BaseResponse<List<Map<String, Object>>> ingredientOptions(@RequestParam Long orgId) {
        List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT i.ingredient_id AS ingredientId, i.ingredient_name AS itemName, i.unit, " +
                "i.wholesale_price AS wholesalePrice, i.retail_price AS retailPrice, i.purchase_price AS purchasePrice, " +
                "s.supplier_name AS supplierName " +
                "FROM dty_ingredient i LEFT JOIN dty_supplier s ON i.default_supplier_id = s.supplier_id " +
                "WHERE i.org_id = ? AND i.status = 1 ORDER BY i.category, i.ingredient_name", orgId);
        return BaseResponse.success(list);
    }

    private String toJson(Object obj) {
        if (obj == null) return "null";
        if (obj instanceof String) return (String) obj;
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            return obj.toString();
        }
    }

    // ==================== 潜在客户管理 ====================

    private void ensurePotentialCustomerTables() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS inst_potential_customer (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  org_id BIGINT NOT NULL,\n" +
                "  elderly_name VARCHAR(50),\n" +
                "  gender VARCHAR(10),\n" +
                "  id_card_no VARCHAR(30),\n" +
                "  source_channel VARCHAR(50),\n" +
                "  status VARCHAR(20) DEFAULT 'POTENTIAL',\n" +
                "  elderly_condition VARCHAR(500),\n" +
                "  room_requirement VARCHAR(500),\n" +
                "  intention_requirement VARCHAR(500),\n" +
                "  create_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS inst_potential_family (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  customer_id BIGINT NOT NULL,\n" +
                "  name VARCHAR(50),\n" +
                "  gender VARCHAR(10),\n" +
                "  id_card_no VARCHAR(30),\n" +
                "  phone VARCHAR(20),\n" +
                "  address VARCHAR(200),\n" +
                "  relationship VARCHAR(30)\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS inst_potential_consult (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  customer_id BIGINT NOT NULL,\n" +
                "  consult_type VARCHAR(20),\n" +
                "  consult_channel VARCHAR(30),\n" +
                "  contact_method VARCHAR(20),\n" +
                "  consultant_name VARCHAR(50),\n" +
                "  phone VARCHAR(20),\n" +
                "  relationship VARCHAR(30),\n" +
                "  consult_date DATETIME,\n" +
                "  registrar VARCHAR(50),\n" +
                "  plan_return_date DATE,\n" +
                "  return_status VARCHAR(20) DEFAULT 'PENDING_RETURN',\n" +
                "  consult_content TEXT,\n" +
                "  register_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS inst_potential_return_visit (\n" +
                "  id BIGINT PRIMARY KEY AUTO_INCREMENT,\n" +
                "  consult_id BIGINT NOT NULL,\n" +
                "  visit_content TEXT,\n" +
                "  visit_date DATETIME,\n" +
                "  plan_next_date DATE,\n" +
                "  creator VARCHAR(50),\n" +
                "  create_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
    }

    /** 潜在客户列表（潜在客户为机构线索，列表不按机构过滤，对登录机构无感显示全部） */
    @GetMapping("/potential-customer/list")
    public BaseResponse<PageResponse<Map<String, Object>>> listPotentialCustomer(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String idCardNo,
            @RequestParam(required = false) String status) {
        ensurePotentialCustomerTables();
        StringBuilder sql = new StringBuilder("SELECT id, elderly_name AS elderlyName, gender, id_card_no AS idCardNo, " +
                "source_channel AS sourceChannel, status, elderly_condition AS elderlyCondition, " +
                "room_requirement AS roomRequirement, intention_requirement AS intentionRequirement, " +
                "create_time AS createTime FROM inst_potential_customer WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (elderlyName != null && !elderlyName.isEmpty()) { sql.append(" AND elderly_name LIKE ?"); params.add("%" + elderlyName + "%"); }
        if (idCardNo != null && !idCardNo.isEmpty()) { sql.append(" AND id_card_no LIKE ?"); params.add("%" + idCardNo + "%"); }
        if (status != null && !status.isEmpty()) { sql.append(" AND status = ?"); params.add(status); }
        sql.append(" ORDER BY create_time DESC");
        int total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM (" + sql + ") t", params.toArray(), Integer.class);
        sql.append(" LIMIT ? OFFSET ?");
        params.add(pageSize); params.add((pageNum - 1) * pageSize);
        List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), params.toArray());
        PageResponse<Map<String, Object>> page = new PageResponse<>();
        page.setTotal((long)total); page.setCurrent((long)pageNum); page.setSize((long)pageSize); page.setRecords(records);
        return BaseResponse.success(page);
    }

    /** 潜在客户详情 */
    @GetMapping("/potential-customer/{id}")
    public BaseResponse<Map<String, Object>> getPotentialCustomer(@PathVariable Long id) {
        ensurePotentialCustomerTables();
        Map<String, Object> customer = jdbcTemplate.queryForMap(
                "SELECT id, elderly_name AS elderlyName, gender, id_card_no AS idCardNo, " +
                "source_channel AS sourceChannel, status, elderly_condition AS elderlyCondition, " +
                "room_requirement AS roomRequirement, intention_requirement AS intentionRequirement, " +
                "create_time AS createTime FROM inst_potential_customer WHERE id = ?", id);
        List<Map<String, Object>> family = jdbcTemplate.queryForList(
                "SELECT id, name, gender, id_card_no AS idCardNo, phone, address, relationship " +
                "FROM inst_potential_family WHERE customer_id = ?", id);
        customer.put("family", family);
        return BaseResponse.success(customer);
    }

    /** 新增潜在客户 */
    @PostMapping("/potential-customer")
    public BaseResponse<Long> createPotentialCustomer(@RequestBody Map<String, Object> body) {
        ensurePotentialCustomerTables();
        jdbcTemplate.update("INSERT INTO inst_potential_customer (org_id, elderly_name, gender, id_card_no, source_channel, status, elderly_condition, room_requirement, intention_requirement) VALUES (?,?,?,?,?,?,?,?,?)",
                body.get("orgId"), body.get("elderlyName"), body.get("gender"), body.get("idCardNo"),
                body.getOrDefault("sourceChannel", "在线咨询"), body.getOrDefault("status", "POTENTIAL"),
                body.get("elderlyCondition"), body.get("roomRequirement"), body.get("intentionRequirement"));
        Long customerId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        // 插入家属
        saveFamilyMembers(customerId, body);
        return BaseResponse.success(customerId);
    }

    /** 更新潜在客户 */
    @PutMapping("/potential-customer/{id}")
    public BaseResponse<Void> updatePotentialCustomer(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        ensurePotentialCustomerTables();
        jdbcTemplate.update("UPDATE inst_potential_customer SET elderly_name=?, gender=?, id_card_no=?, source_channel=?, status=?, elderly_condition=?, room_requirement=?, intention_requirement=? WHERE id=?",
                body.get("elderlyName"), body.get("gender"), body.get("idCardNo"),
                body.getOrDefault("sourceChannel", "在线咨询"), body.getOrDefault("status", "POTENTIAL"),
                body.get("elderlyCondition"), body.get("roomRequirement"), body.get("intentionRequirement"), id);
        // 先删旧家属再插新的
        jdbcTemplate.update("DELETE FROM inst_potential_family WHERE customer_id = ?", id);
        saveFamilyMembers(id, body);
        return BaseResponse.success(null);
    }

    private void saveFamilyMembers(Long customerId, Map<String, Object> body) {
        List<Map<String, Object>> families = (List<Map<String, Object>>) body.get("family");
        if (families != null) {
            for (Map<String, Object> f : families) {
                jdbcTemplate.update("INSERT INTO inst_potential_family (customer_id, name, gender, id_card_no, phone, address, relationship) VALUES (?,?,?,?,?,?,?)",
                        customerId, f.get("name"), f.get("gender"), f.get("idCardNo"),
                        f.get("phone"), f.get("address"), f.get("relationship"));
            }
        }
    }

    /** 删除潜在客户（级联删除家属和咨询记录） */
    @DeleteMapping("/potential-customer/{id}")
    public BaseResponse<Void> deletePotentialCustomer(@PathVariable Long id) {
        ensurePotentialCustomerTables();
        jdbcTemplate.update("DELETE FROM inst_potential_consult WHERE customer_id = ?", id);
        jdbcTemplate.update("DELETE FROM inst_potential_family WHERE customer_id = ?", id);
        jdbcTemplate.update("DELETE FROM inst_potential_customer WHERE id = ?", id);
        return BaseResponse.success(null);
    }

    /** 更新潜在客户（POST 版，兼容前端） */
    @PostMapping("/potential-customer/update")
    public BaseResponse<Void> updatePotentialCustomerPost(@RequestParam Long id, @RequestBody Map<String, Object> body) {
        ensurePotentialCustomerTables();
        jdbcTemplate.update("UPDATE inst_potential_customer SET elderly_name=?, gender=?, id_card_no=?, source_channel=?, status=?, elderly_condition=?, room_requirement=?, intention_requirement=? WHERE id=?",
                body.get("elderlyName"), body.get("gender"), body.get("idCardNo"),
                body.getOrDefault("sourceChannel", "在线咨询"), body.getOrDefault("status", "POTENTIAL"),
                body.get("elderlyCondition"), body.get("roomRequirement"), body.get("intentionRequirement"), id);
        jdbcTemplate.update("DELETE FROM inst_potential_family WHERE customer_id = ?", id);
        saveFamilyMembers(id, body);
        return BaseResponse.success(null);
    }

    /** 删除潜在客户（POST 版，兼容前端） */
    @PostMapping("/potential-customer/delete")
    public BaseResponse<Void> deletePotentialCustomerPost(@RequestParam Long id) {
        ensurePotentialCustomerTables();
        jdbcTemplate.update("DELETE FROM inst_potential_consult WHERE customer_id = ?", id);
        jdbcTemplate.update("DELETE FROM inst_potential_family WHERE customer_id = ?", id);
        jdbcTemplate.update("DELETE FROM inst_potential_customer WHERE id = ?", id);
        return BaseResponse.success(null);
    }

    /** 咨询记录列表 */
    @GetMapping("/potential-customer/{customerId}/consults")
    public BaseResponse<List<Map<String, Object>>> listConsults(@PathVariable Long customerId) {
        ensurePotentialCustomerTables();
        List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT id, consult_type AS consultType, consult_channel AS consultChannel, " +
                "contact_method AS contactMethod, consultant_name AS consultantName, phone, relationship, " +
                "consult_date AS consultDate, registrar, plan_return_date AS planReturnDate, " +
                "return_status AS returnStatus, consult_content AS consultContent, " +
                "register_time AS registerTime FROM inst_potential_consult WHERE customer_id = ? ORDER BY consult_date DESC", customerId);
        return BaseResponse.success(list);
    }

    /** 新增咨询记录 */
    @PostMapping("/potential-customer/{customerId}/consult")
    public BaseResponse<Long> createConsult(@PathVariable Long customerId, @RequestBody Map<String, Object> body) {
        ensurePotentialCustomerTables();
        jdbcTemplate.update("INSERT INTO inst_potential_consult (customer_id, consult_type, consult_channel, contact_method, consultant_name, phone, relationship, consult_date, registrar, plan_return_date, return_status, consult_content) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)",
                customerId, body.get("consultType"), body.get("consultChannel"), body.getOrDefault("contactMethod", ""),
                body.get("consultantName"), body.get("phone"), body.get("relationship"),
                body.get("consultDate"), body.get("registrar"), emptyToNull(body.get("planReturnDate")),
                body.getOrDefault("returnStatus", "PENDING_RETURN"), body.get("consultContent"));
        return BaseResponse.success(jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class));
    }

    /** 更新咨询记录 */
    @PutMapping("/potential-customer/consult/{id}")
    public BaseResponse<Void> updateConsult(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        ensurePotentialCustomerTables();
        jdbcTemplate.update("UPDATE inst_potential_consult SET consult_type=?, consult_channel=?, contact_method=?, consultant_name=?, phone=?, relationship=?, plan_return_date=?, return_status=?, consult_content=? WHERE id=?",
                body.get("consultType"), body.get("consultChannel"), body.getOrDefault("contactMethod", ""),
                body.get("consultantName"), body.get("phone"), body.get("relationship"),
                emptyToNull(body.get("planReturnDate")), body.get("returnStatus"), body.get("consultContent"), id);
        return BaseResponse.success(null);
    }

    /** 删除咨询记录 */
    @DeleteMapping("/potential-customer/consult/{id}")
    public BaseResponse<Void> deleteConsult(@PathVariable Long id) {
        ensurePotentialCustomerTables();
        jdbcTemplate.update("DELETE FROM inst_potential_return_visit WHERE consult_id = ?", id);
        jdbcTemplate.update("DELETE FROM inst_potential_consult WHERE id = ?", id);
        return BaseResponse.success(null);
    }

    /** 咨询记录详情（含回访状态） */
    @GetMapping("/potential-customer/consult/{id}")
    public BaseResponse<Map<String, Object>> getConsultDetail(@PathVariable Long id) {
        ensurePotentialCustomerTables();
        List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT id, customer_id AS customerId, consult_type AS consultType, consult_channel AS consultChannel, " +
                "contact_method AS contactMethod, consultant_name AS consultantName, phone, relationship, " +
                "consult_date AS consultDate, registrar, plan_return_date AS planReturnDate, " +
                "return_status AS returnStatus, consult_content AS consultContent, " +
                "register_time AS registerTime FROM inst_potential_consult WHERE id = ?", id);
        if (list.isEmpty()) {
            return BaseResponse.success(new java.util.HashMap<>());
        }
        return BaseResponse.success(list.get(0));
    }

    /** 回访记录列表 */
    @GetMapping("/potential-customer/consult/{consultId}/return-visits")
    public BaseResponse<List<Map<String, Object>>> listReturnVisits(@PathVariable Long consultId) {
        ensurePotentialCustomerTables();
        List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT id, visit_content AS visitContent, visit_date AS visitDate, " +
                "plan_next_date AS planNextDate, creator, create_time AS createTime " +
                "FROM inst_potential_return_visit WHERE consult_id = ? ORDER BY visit_date DESC", consultId);
        return BaseResponse.success(list);
    }

    /** 新增回访记录 */
    @PostMapping("/potential-customer/consult/{consultId}/return-visit")
    public BaseResponse<Long> createReturnVisit(@PathVariable Long consultId, @RequestBody Map<String, Object> body) {
        ensurePotentialCustomerTables();
        // 更新咨询的回访状态为已回访
        jdbcTemplate.update("UPDATE inst_potential_consult SET return_status = 'RETURNED' WHERE id = ?", consultId);
        jdbcTemplate.update("INSERT INTO inst_potential_return_visit (consult_id, visit_content, visit_date, plan_next_date, creator) VALUES (?,?,?,?,?)",
                consultId, body.get("visitContent"), body.get("visitDate"),
                emptyToNull(body.get("planNextDate")), body.getOrDefault("creator", "张敏"));
        return BaseResponse.success(jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class));
    }

    /** 编辑回访记录 */
    @PutMapping("/potential-customer/return-visit/{id}")
    public BaseResponse<Void> updateReturnVisit(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        ensurePotentialCustomerTables();
        jdbcTemplate.update("UPDATE inst_potential_return_visit SET visit_content=?, visit_date=?, plan_next_date=? WHERE id=?",
                body.get("visitContent"), body.get("visitDate"),
                emptyToNull(body.get("planNextDate")), id);
        return BaseResponse.success(null);
    }

    private Object emptyToNull(Object val) {
        if (val == null || "".equals(val.toString().trim())) return null;
        return val;
    }

    // ====================== 老人排班管理 ======================

    private static final List<String> SHIFT_NAMES = Arrays.asList("白班", "夜班");
    private static final List<String> WEEK_DAYS = Arrays.asList("周一", "周二", "周三", "周四", "周五", "周六", "周日");

    /** 查询某老人的全部排班 */
    @GetMapping("/elder-schedule/list")
    public BaseResponse<List<ElderSchedule>> listElderSchedule(@RequestParam Long elderlyId) {
        QueryWrapper<ElderSchedule> qw = new QueryWrapper<>();
        qw.eq("elderly_id", elderlyId);
        return BaseResponse.success(elderScheduleService.list(qw));
    }

    /** 保存某老人的排班（全量覆盖）。body: [{shiftName, weekDay, caregiverId, caregiverName}, ...] */
    @PostMapping("/elder-schedule/save")
    public BaseResponse<Boolean> saveElderSchedule(@RequestParam Long elderlyId,
                                                   @RequestBody List<ElderSchedule> schedules) {
        QueryWrapper<ElderSchedule> qw = new QueryWrapper<>();
        qw.eq("elderly_id", elderlyId);
        elderScheduleService.remove(qw);
        if (schedules != null && !schedules.isEmpty()) {
            for (ElderSchedule s : schedules) {
                s.setId(null);
                s.setElderlyId(elderlyId);
            }
            elderScheduleService.saveBatch(schedules);
        }
        return BaseResponse.success(true);
    }

    /** 一键自动分配：把护工轮询填入白班/夜班 × 周一~周日 */
    @PostMapping("/elder-schedule/auto")
    public BaseResponse<List<ElderSchedule>> autoElderSchedule(@RequestParam Long elderlyId,
                                                               @RequestParam(required = false) Long orgId) {
        // 取可用护工（sys_caregiver 表）
        List<Map<String, Object>> caregivers = jdbcTemplate.queryForList(
            "SELECT caregiver_id, staff_name FROM sys_caregiver");
        if (caregivers.isEmpty()) {
            return BaseResponse.error("暂无可用护工，无法自动分配");
        }
        List<ElderSchedule> result = new ArrayList<>();
        int idx = 0;
        for (String shift : SHIFT_NAMES) {
            for (String day : WEEK_DAYS) {
                Map<String, Object> cg = caregivers.get(idx % caregivers.size());
                idx++;
                ElderSchedule s = new ElderSchedule();
                s.setElderlyId(elderlyId);
                s.setShiftName(shift);
                s.setWeekDay(day);
                Object cid = cg.get("caregiver_id");
                s.setCaregiverId(cid == null ? null : ((Number) cid).longValue());
                s.setCaregiverName((String) cg.get("staff_name"));
                result.add(s);
            }
        }
        // 自动保存
        QueryWrapper<ElderSchedule> qw = new QueryWrapper<>();
        qw.eq("elderly_id", elderlyId);
        elderScheduleService.remove(qw);
        elderScheduleService.saveBatch(result);
        return BaseResponse.success(result);
    }

    // ====================== 护理计划（计划任务）======================

    /** 查询某老人的护理计划列表 */
    @GetMapping("/care-plan/list")
    public BaseResponse<List<ElderCarePlan>> listCarePlan(
            @RequestParam Long elderlyId,
            @RequestParam(defaultValue = "daily") String planType) {
        QueryWrapper<ElderCarePlan> qw = new QueryWrapper<>();
        qw.eq("elderly_id", elderlyId);
        qw.eq("plan_type", planType);
        qw.orderByAsc("start_time");
        return BaseResponse.success(elderCarePlanService.list(qw));
    }

    /** 保存某老人的护理计划（全量覆盖）。body: [{taskName, startTime, endTime, remark}, ...] */
    @PostMapping("/care-plan/save")
    public BaseResponse<Boolean> saveCarePlan(@RequestBody List<ElderCarePlan> plans) {
        if (plans == null || plans.isEmpty()) {
            return BaseResponse.success(true);
        }
        // 取第一条的 elderlyId 和 planType 作为删除条件
        ElderCarePlan first = plans.get(0);
        Long elderlyId = first.getElderlyId();
        String planType = first.getPlanType();
        if (elderlyId == null || planType == null) {
            return BaseResponse.error("缺少 elderlyId 或 planType");
        }
        // 先删旧数据
        QueryWrapper<ElderCarePlan> qw = new QueryWrapper<>();
        qw.eq("elderly_id", elderlyId);
        qw.eq("plan_type", planType);
        elderCarePlanService.remove(qw);
        // 清空 id 后批量插入
        for (ElderCarePlan p : plans) {
            p.setId(null);
            p.setElderlyId(elderlyId);
            p.setPlanType(planType);
        }
        elderCarePlanService.saveBatch(plans);
        return BaseResponse.success(true);
    }

    // ==================== 预定登记 ====================

    /** 预定登记列表（分页+搜索） */
    @GetMapping("/booking/list")
    public BaseResponse<Map<String, Object>> listBookings(
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String idCard,
            @RequestParam(required = false) Long bedId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            QueryWrapper<ResBooking> qw = new QueryWrapper<>();
            if (elderlyName != null && !elderlyName.isEmpty()) qw.like("elderly_name", elderlyName);
            if (idCard != null && !idCard.isEmpty()) qw.like("id_card", idCard);
            if (bedId != null) qw.eq("bed_id", bedId);
            if (status != null && !status.isEmpty()) qw.eq("status", status);
            qw.orderByDesc("created_at");

            com.baomidou.mybatisplus.extension.plugins.pagination.Page<ResBooking> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
            resBookingService.page(page, qw);

            // 给每条记录设置 bookingId = id
            for (ResBooking b : page.getRecords()) { b.setBookingId(b.getId()); }

            // 批量回填老人头像
            List<Long> eids = page.getRecords().stream()
                .map(ResBooking::getElderlyId).filter(e -> e != null).collect(java.util.stream.Collectors.toList());
            if (!eids.isEmpty()) {
                String inSql = eids.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(","));
                List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "SELECT elderly_id, profile_photo FROM res_elderly WHERE elderly_id IN (" + inSql + ")");
                Map<Long, String> photoMap = new java.util.HashMap<>();
                for (Map<String, Object> r : rows) {
                    Object idv = r.get("elderly_id");
                    Long key = (idv instanceof java.math.BigInteger) ? ((java.math.BigInteger) idv).longValue() : ((Number) idv).longValue();
                    photoMap.put(key, (String) r.get("profile_photo"));
                }
                for (ResBooking b : page.getRecords()) {
                    b.setAvatar(photoMap.get(b.getElderlyId()));
                }
            }

            // 批量回填真实床位号（从 fac_bed 表）
            List<Long> bidList = page.getRecords().stream()
                .map(ResBooking::getBedId).filter(bd -> bd != null && bd > 0).collect(java.util.stream.Collectors.toList());
            if (!bidList.isEmpty()) {
                String bedInSql = bidList.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(","));
                List<Map<String, Object>> bedRows = jdbcTemplate.queryForList(
                    "SELECT bed_id, bed_no FROM fac_bed WHERE bed_id IN (" + bedInSql + ")");
                Map<Long, String> bedNoMap = new java.util.HashMap<>();
                for (Map<String, Object> br : bedRows) {
                    Object bv = br.get("bed_id");
                    Long bk = (bv instanceof java.math.BigInteger) ? ((java.math.BigInteger) bv).longValue() : ((Number) bv).longValue();
                    bedNoMap.put(bk, (String) br.get("bed_no"));
                }
                for (ResBooking b : page.getRecords()) {
                    if (b.getBedId() != null && b.getBedId() > 0 && bedNoMap.containsKey(b.getBedId())) {
                        b.setBedNo(bedNoMap.get(b.getBedId()));
                    }
                }
            }

            // 批量回填预定协议文件（使用 MP 服务）
            if (!eids.isEmpty()) {
                com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.example.elderlycare.entity.ResElderFile> fileQw =
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
                fileQw.in("elderly_id", eids).eq("doc_key", "booking_agreement")
                      .eq("deleted", 0).orderByDesc("uploaded_at");
                List<com.example.elderlycare.entity.ResElderFile> allFiles = elderFileService.list(fileQw);

                java.util.Map<Long, List<Map<String, Object>>> agreementMap = new java.util.LinkedHashMap<>();
                for (com.example.elderlycare.entity.ResElderFile ef : allFiles) {
                    java.util.Map<String, Object> fm = new java.util.HashMap<>();
                    fm.put("elderly_id", ef.getElderlyId());
                    fm.put("file_name", ef.getFileName());
                    fm.put("file_url", ef.getFileUrl());
                    agreementMap.computeIfAbsent(ef.getElderlyId(), k -> new java.util.ArrayList<>()).add(fm);
                }
                for (ResBooking b : page.getRecords()) {
                    if (b.getElderlyId() != null && agreementMap.containsKey(b.getElderlyId())) {
                        b.setAgreements(agreementMap.get(b.getElderlyId()));
                    }
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("list", page.getRecords());
            result.put("total", page.getTotal());
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /** 预定详情 */
    @GetMapping("/booking/detail")
    public BaseResponse<ResBooking> bookingDetail(@RequestParam Long id) {
        ResBooking b = resBookingService.getById(id);
        if (b == null) return BaseResponse.error(404, "记录不存在");
        b.setBookingId(b.getId());
        // 回填预定协议文件
        if (b.getElderlyId() != null) {
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.example.elderlycare.entity.ResElderFile> fileQw =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            fileQw.eq("elderly_id", b.getElderlyId()).eq("doc_key", "booking_agreement")
                  .eq("deleted", 0).orderByDesc("uploaded_at");
            List<com.example.elderlycare.entity.ResElderFile> files = elderFileService.list(fileQw);
            if (!files.isEmpty()) {
                java.util.List<Map<String, Object>> agreements = new java.util.ArrayList<>();
                for (com.example.elderlycare.entity.ResElderFile ef : files) {
                    java.util.Map<String, Object> fm = new java.util.HashMap<>();
                    fm.put("elderly_id", ef.getElderlyId());
                    fm.put("file_name", ef.getFileName());
                    fm.put("file_url", ef.getFileUrl());
                    agreements.add(fm);
                }
                b.setAgreements(agreements);
            }
        }
        return BaseResponse.success(b);
    }

    /** 新增预定 */
    @PostMapping("/booking/save")
    public BaseResponse<Long> saveBooking(@RequestBody ResBooking booking) {
        try {
            booking.setId(null);
            booking.setStatus("PENDING");
            resBookingService.save(booking);
            return BaseResponse.success(booking.getId());
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    /** 编辑预定 */
    @PostMapping("/booking/update")
    public BaseResponse<Boolean> updateBooking(@RequestBody ResBooking booking) {
        try {
            if (booking.getId() == null) return BaseResponse.error(400, "缺少ID");
            resBookingService.updateById(booking);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    /** 删除预定 */
    @PostMapping("/booking/delete")
    public BaseResponse<Boolean> deleteBooking(@RequestParam Long id) {
        try {
            resBookingService.removeById(id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    /** 提交预定 */
    @PostMapping("/booking/submit")
    public BaseResponse<Boolean> submitBooking(@RequestParam Long id) {
        try {
            ResBooking b = resBookingService.getById(id);
            if (b == null) return BaseResponse.error(404, "记录不存在");
            b.setStatus("SUBMITTED");
            resBookingService.updateById(b);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    /** 取消预定 */
    @PostMapping("/booking/cancel")
    public BaseResponse<Boolean> cancelBooking(@RequestParam Long id) {
        try {
            ResBooking b = resBookingService.getById(id);
            if (b == null) return BaseResponse.error(404, "记录不存在");
            b.setStatus("CANCELLED");
            resBookingService.updateById(b);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    // ====================== 入院管理 ======================
    @Autowired
    private ResAdmissionService resAdmissionService;

    @Autowired
    private ResDischargeService resDischargeService;

    @GetMapping("/admission/list")
    public BaseResponse<Map<String, Object>> listAdmissions(
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String idCard,
            @RequestParam(required = false) Long bedId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            QueryWrapper<ResAdmission> qw = new QueryWrapper<>();
            if (elderlyName != null && !elderlyName.isEmpty()) qw.like("elderly_name", elderlyName);
            if (idCard != null && !idCard.isEmpty()) qw.like("id_card", idCard);
            if (bedId != null) qw.eq("bed_id", bedId);
            if (status != null && !status.isEmpty()) qw.eq("status", status);
            qw.orderByDesc("created_at");
            Page<ResAdmission> page = new Page<>(pageNum, pageSize);
            resAdmissionService.page(page, qw);
            // 回填头像和床位号
            for (ResAdmission a : page.getRecords()) {
                if (a.getElderlyId() != null) {
                    ResElderly e = elderlyService.getById(a.getElderlyId());
                    if (e != null && e.getProfilePhoto() != null) {
                        a.setAvatar(e.getProfilePhoto());
                    }
                }
                if (a.getBedId() != null) {
                    FacBed bed = bedService.getById(a.getBedId());
                    if (bed != null) {
                        a.setBedNo(bed.getBedNo());
                    }
                }
            }
            Map<String, Object> result = new HashMap<>();
            result.put("list", page.getRecords());
            result.put("total", page.getTotal());
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/admission/detail")
    public BaseResponse<ResAdmission> admissionDetail(@RequestParam Long id) {
        try {
            ResAdmission a = resAdmissionService.getById(id);
            if (a == null) return BaseResponse.error(404, "记录不存在");
            // 回填头像
            if (a.getElderlyId() != null) {
                ResElderly e = elderlyService.getById(a.getElderlyId());
                if (e != null && e.getProfilePhoto() != null) {
                    a.setAvatar(e.getProfilePhoto());
                }
            }
            // 回填床位号
            if (a.getBedId() != null) {
                FacBed bed = bedService.getById(a.getBedId());
                if (bed != null) {
                    a.setBedNo(bed.getBedNo());
                }
            }
            return BaseResponse.success(a);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/admission/save")
    public BaseResponse<Long> saveAdmission(@RequestBody ResAdmission admission) {
        try {
            admission.setId(null);
            admission.setStatus("PENDING");
            if (admission.getApplicantTime() == null) {
                admission.setApplicantTime(java.time.LocalDateTime.now());
            }
            // 计算合计
            BigDecimal total = BigDecimal.ZERO;
            if (admission.getBedFee() != null) total = total.add(admission.getBedFee());
            if (admission.getCareFee() != null) total = total.add(admission.getCareFee());
            if (admission.getMealFee() != null) total = total.add(admission.getMealFee());
            if (admission.getDeposit() != null) total = total.add(admission.getDeposit());
            if (admission.getOneTimeFee() != null) total = total.add(admission.getOneTimeFee());
            admission.setTotalAmount(total);
            resAdmissionService.save(admission);
            return BaseResponse.success(admission.getId());
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @PostMapping("/admission/update")
    public BaseResponse<Boolean> updateAdmission(@RequestBody ResAdmission admission) {
        try {
            // 计算合计
            BigDecimal total = BigDecimal.ZERO;
            if (admission.getBedFee() != null) total = total.add(admission.getBedFee());
            if (admission.getCareFee() != null) total = total.add(admission.getCareFee());
            if (admission.getMealFee() != null) total = total.add(admission.getMealFee());
            if (admission.getDeposit() != null) total = total.add(admission.getDeposit());
            if (admission.getOneTimeFee() != null) total = total.add(admission.getOneTimeFee());
            admission.setTotalAmount(total);
            resAdmissionService.updateById(admission);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @PostMapping("/admission/delete")
    public BaseResponse<Boolean> deleteAdmission(@RequestParam Long id) {
        try {
            resAdmissionService.removeById(id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    /** 体检完成（待提交→下单） */
    @PostMapping("/admission/submit")
    public BaseResponse<Boolean> submitAdmission(@RequestParam Long id) {
        try {
            ResAdmission a = resAdmissionService.getById(id);
            if (a == null) return BaseResponse.error(404, "记录不存在");
            a.setStatus("ORDERING");
            resAdmissionService.updateById(a);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    /** 评估（下单→评估） */
    @PostMapping("/admission/assess")
    public BaseResponse<Boolean> assessAdmission(@RequestParam Long id) {
        try {
            ResAdmission a = resAdmissionService.getById(id);
            if (a == null) return BaseResponse.error(404, "记录不存在");
            a.setStatus("ASSESSING");
            resAdmissionService.updateById(a);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    /** 完成入住（评估→已完成） */
    @PostMapping("/admission/finish")
    public BaseResponse<Boolean> finishAdmission(@RequestParam Long id) {
        try {
            ResAdmission a = resAdmissionService.getById(id);
            if (a == null) return BaseResponse.error(404, "记录不存在");
            a.setStatus("COMPLETED");
            resAdmissionService.updateById(a);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    /** 取消入院 */
    @PostMapping("/admission/cancel")
    public BaseResponse<Boolean> cancelAdmission(@RequestParam Long id) {
        try {
            ResAdmission a = resAdmissionService.getById(id);
            if (a == null) return BaseResponse.error(404, "记录不存在");
            a.setStatus("CANCELLED");
            resAdmissionService.updateById(a);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    // ====================== 出院管理 ======================

    @GetMapping("/discharge/list")
    public BaseResponse<Map<String, Object>> listDischarges(
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String idCard,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            QueryWrapper<ResDischarge> qw = new QueryWrapper<>();
            if (elderlyName != null && !elderlyName.isEmpty()) qw.like("elderly_name", elderlyName);
            if (idCard != null && !idCard.isEmpty()) qw.like("id_card", idCard);
            if (gender != null && !gender.isEmpty()) qw.eq("gender", gender);
            if (status != null && !status.isEmpty()) qw.eq("status", status);
            qw.orderByDesc("created_at");
            Page<ResDischarge> page = new Page<>(pageNum, pageSize);
            resDischargeService.page(page, qw);
            Map<String, Object> result = new HashMap<>();
            result.put("list", page.getRecords());
            result.put("total", page.getTotal());
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @GetMapping("/discharge/detail")
    public BaseResponse<ResDischarge> detailDischarge(@RequestParam Long id) {
        try {
            ResDischarge d = resDischargeService.getById(id);
            if (d == null) return BaseResponse.error(404, "记录不存在");
            return BaseResponse.success(d);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @PostMapping("/discharge/save")
    public BaseResponse<Boolean> saveDischarge(@RequestBody ResDischarge discharge) {
        try {
            // 强制状态为待出院
            if (discharge.getStatus() == null || discharge.getStatus().isEmpty()) {
                discharge.setStatus("PENDING");
            }
            // 如果有床位ID，回填床位号和房间号
            if (discharge.getBedId() != null) {
                FacBed bed = bedService.getById(discharge.getBedId());
                if (bed != null) {
                    discharge.setBedNo(bed.getBedNo());
                    discharge.setRoomNo(bed.getRoomNo() != null ? bed.getRoomNo() : "");
                }
            }
            resDischargeService.save(discharge);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }

    @PostMapping("/discharge/update")
    public BaseResponse<Boolean> updateDischarge(@RequestBody ResDischarge discharge) {
        try {
            resDischargeService.updateById(discharge);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "更新失败: " + e.getMessage()); }
    }

    @PostMapping("/discharge/delete")
    public BaseResponse<Boolean> deleteDischarge(@RequestParam Long id) {
        try {
            resDischargeService.removeById(id);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "删除失败: " + e.getMessage()); }
    }

    /** 确认出院（待出院→已出院，并联动释放床位、更新入院记录） */
    @PostMapping("/discharge/confirm")
    public BaseResponse<Boolean> confirmDischarge(@RequestParam Long id) {
        try {
            ResDischarge d = resDischargeService.getById(id);
            if (d == null) return BaseResponse.error(404, "记录不存在");
            if (!"PENDING".equals(d.getStatus())) return BaseResponse.error(400, "仅待出院记录可以确认出院");
            d.setStatus("COMPLETED");
            d.setActualDate(java.time.LocalDate.now());
            resDischargeService.updateById(d);

            // 联动1：释放床位（该床位当前为占用状态则释放；一个床位只住一人，按 bed_id 定位即可，
            // 不强制校验 current_elderly_id，避免脏数据导致床位无法释放）
            if (d.getBedId() != null) {
                jdbcTemplate.update(
                    "UPDATE fac_bed SET current_elderly_id = NULL, status = 'AVAILABLE' " +
                    "WHERE bed_id = ? AND status = 'OCCUPIED'",
                    d.getBedId());
                try {
                    jdbcTemplate.update("UPDATE res_elderly SET bed_id = NULL WHERE elderly_id = ?", d.getElderlyId());
                } catch (Exception e2) { e2.printStackTrace(); }
            }

            // 联动2：将该老人最新的有效入院记录标记为已出院
            try {
                QueryWrapper<ResAdmission> aw = new QueryWrapper<>();
                aw.eq("elderly_id", d.getElderlyId())
                  .ne("status", "CANCELLED")
                  .ne("status", "DISCHARGED")
                  .orderByDesc("created_at")
                  .last("LIMIT 1");
                ResAdmission adm = resAdmissionService.getOne(aw);
                if (adm != null) {
                    adm.setStatus("DISCHARGED");
                    resAdmissionService.updateById(adm);
                }
            } catch (Exception e3) { e3.printStackTrace(); }

            // 联动3：更新老人表的入住状态为已出院（解决出院后入院管理/老人档案状态不同步问题）
            try {
                jdbcTemplate.update(
                    "UPDATE res_elderly SET check_in_status = '已出院', check_out_date = CURDATE() WHERE elderly_id = ?",
                    d.getElderlyId());
            } catch (Exception e4) { e4.printStackTrace(); }

            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "操作失败: " + e.getMessage()); }
    }

    /** 取消出院 */
    @PostMapping("/discharge/cancel")
    public BaseResponse<Boolean> cancelDischarge(@RequestParam Long id) {
        try {
            ResDischarge d = resDischargeService.getById(id);
            if (d == null) return BaseResponse.error(404, "记录不存在");
            d.setStatus("CANCELLED");
            resDischargeService.updateById(d);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "操作失败: " + e.getMessage()); }
    }

    // ====================== 护理等级变更 ======================
    @GetMapping("/care-level-change/list")
    public BaseResponse<Map<String, Object>> listCareLevelChange(
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String idCard,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder countSql = new StringBuilder("SELECT COUNT(*) FROM res_care_level_change clc WHERE 1=1");
            StringBuilder dataSql = new StringBuilder(
                "SELECT clc.id, clc.elderly_id AS elderlyId, clc.elderly_name AS elderlyName, " +
                "clc.old_level AS oldLevel, clc.new_level AS newLevel, " +
                "clc.change_reason AS changeReason, clc.apply_date AS applyDate, " +
                "clc.status, clc.reviewer, clc.created_at AS createdAt, " +
                "e.gender, e.id_card AS idCard, b.bed_no AS bedNo, r.room_no AS roomNo " +
                "FROM res_care_level_change clc " +
                "LEFT JOIN res_elderly e ON clc.elderly_id = e.elderly_id " +
                "LEFT JOIN fac_bed b ON e.bed_id = b.bed_id " +
                "LEFT JOIN fac_room r ON b.room_no = r.room_no WHERE 1=1");
            if (elderlyName != null && !elderlyName.isEmpty()) { countSql.append(" AND clc.elderly_name LIKE '%").append(elderlyName).append("%'"); dataSql.append(" AND clc.elderly_name LIKE '%").append(elderlyName).append("%'"); }
            if (idCard != null && !idCard.isEmpty()) { countSql.append(" AND e.id_card LIKE '%").append(idCard).append("%'"); dataSql.append(" AND e.id_card LIKE '%").append(idCard).append("%'"); }
            if (gender != null && !gender.isEmpty()) { countSql.append(" AND e.gender='").append(gender).append("'"); dataSql.append(" AND e.gender='").append(gender).append("'"); }
            if (status != null && !status.isEmpty()) { countSql.append(" AND clc.status='").append(status).append("'"); dataSql.append(" AND clc.status='").append(status).append("'"); }
            dataSql.append(" ORDER BY clc.created_at DESC LIMIT ").append((pageNum - 1) * pageSize).append(", ").append(pageSize);
            Integer total = jdbcTemplate.queryForObject(countSql.toString(), Integer.class);
            List<Map<String, Object>> list = jdbcTemplate.queryForList(dataSql.toString());
            Map<String, Object> result = new HashMap<>();
            result.put("list", list); result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }
    @PostMapping("/care-level-change/save")
    public BaseResponse<Long> saveCareLevelChange(@RequestBody CareLevelChange entity) {
        try { entity.setId(null); entity.setStatus("PENDING"); careLevelChangeService.save(entity); return BaseResponse.success(entity.getId()); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }
    @PostMapping("/care-level-change/update")
    public BaseResponse<Boolean> updateCareLevelChange(@RequestBody CareLevelChange entity) {
        try { if (entity.getId() == null) return BaseResponse.error(400, "缺少ID"); careLevelChangeService.updateById(entity); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "更新失败: " + e.getMessage()); }
    }
    @PostMapping("/care-level-change/delete")
    public BaseResponse<Boolean> deleteCareLevelChange(@RequestParam Long id) {
        try { careLevelChangeService.removeById(id); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "删除失败: " + e.getMessage()); }
    }
    @PostMapping("/care-level-change/approve")
    public BaseResponse<Boolean> approveCareLevelChange(@RequestParam Long id, @RequestParam(required = false) String reviewer) {
        try { CareLevelChange e = careLevelChangeService.getById(id); if (e == null) return BaseResponse.error(404, "记录不存在"); e.setStatus("APPROVED"); e.setReviewer(reviewer); e.setReviewTime(LocalDateTime.now()); careLevelChangeService.updateById(e); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "审批失败: " + e.getMessage()); }
    }
    @PostMapping("/care-level-change/reject")
    public BaseResponse<Boolean> rejectCareLevelChange(@RequestParam Long id, @RequestParam(required = false) String reviewer) {
        try { CareLevelChange e = careLevelChangeService.getById(id); if (e == null) return BaseResponse.error(404, "记录不存在"); e.setStatus("REJECTED"); e.setReviewer(reviewer); e.setReviewTime(LocalDateTime.now()); careLevelChangeService.updateById(e); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "审批失败: " + e.getMessage()); }
    }

    // 护理等级变更详情
    @GetMapping("/care-level-change/{id}")
    public BaseResponse<Map<String, Object>> getCareLevelChangeDetail(@PathVariable Long id) {
        try {
            CareLevelChange clc = careLevelChangeService.getById(id);
            if (clc == null) return BaseResponse.error(404, "记录不存在");
            Map<String, Object> detail = new HashMap<>();
            detail.put("id", clc.getId());
            detail.put("elderlyId", clc.getElderlyId());
            detail.put("elderlyName", clc.getElderlyName());
            detail.put("oldLevel", clc.getOldLevel());
            detail.put("newLevel", clc.getNewLevel());
            detail.put("changeReason", clc.getChangeReason());
            detail.put("applyDate", clc.getApplyDate() != null ? clc.getApplyDate().toString() : "");
            detail.put("status", clc.getStatus());
            detail.put("reviewer", clc.getReviewer());

            // 老人信息
            String elderlySql = "SELECT e.elderly_name AS name, e.gender, e.id_card AS idCard, " +
                "e.phone, e.address_before AS address, e.profile_photo AS avatar, " +
                "e.birthday, e.age, e.marital_status AS maritalStatus, " +
                "e.emergency_contact AS emergencyContact, e.emergency_phone AS emergencyPhone, " +
                "e.check_in_date AS checkInDate, e.caregiver_name AS caregiverName, " +
                "e.care_level_id AS careLevelId, " +
                "e.origin_place AS originPlace, e.household_address AS householdAddress, " +
                "e.nation AS nation, e.political_status AS politicalStatus, " +
                "e.social_security_no AS socialSecurityNo, e.education_level AS educationLevel, " +
                "e.highest_degree AS highestDegree, " +
                "b.bed_no AS bedNo, r.room_no AS roomNo " +
                "FROM res_elderly e LEFT JOIN fac_bed b ON e.bed_id = b.bed_id " +
                "LEFT JOIN fac_room r ON b.room_no = r.room_no WHERE e.elderly_id = " + clc.getElderlyId();
            List<Map<String, Object>> elist = jdbcTemplate.queryForList(elderlySql);
            if (!elist.isEmpty()) { Map<String, Object> ei = elist.get(0); detail.putAll(ei); }

            // 审批流程（带头像）
            List<Map<String, Object>> flow = jdbcTemplate.queryForList(
                "SELECT user_id AS userId, real_name AS name, avatar_url AS avatar FROM sys_user WHERE status=1 ORDER BY user_id LIMIT 3");
            // 给审批流补全空头像
            for (Map<String, Object> node : flow) {
                if (node.get("avatar") == null || "".equals(node.get("avatar"))) {
                    node.put("avatar", "/uploads/avatars/default-avatar.png");
                }
            }
            detail.put("approvalFlow", flow);

            // 日志（结构化，含头像）
            List<Map<String, Object>> logs = new ArrayList<>();
            // 查提交人信息
            String submitterSql = "SELECT real_name AS name, avatar_url AS avatar FROM sys_user WHERE status=1 LIMIT 1";
            List<Map<String, Object>> submitterList = jdbcTemplate.queryForList(submitterSql);
            String submitterAvatar = (!submitterList.isEmpty() && submitterList.get(0).get("avatar") != null)
                ? String.valueOf(submitterList.get(0).get("avatar")) : "/uploads/avatars/default-avatar.png";
            if ("".equals(submitterAvatar)) submitterAvatar = "/uploads/avatars/default-avatar.png";

            Map<String, Object> log1 = new HashMap<>();
            log1.put("user", clc.getReviewer() != null ? clc.getReviewer() : "申请人");
            log1.put("action", "提交了护理等级变更申请");
            log1.put("time", clc.getApplyDate() != null ? clc.getApplyDate().toString() : "");
            log1.put("avatar", submitterAvatar);
            logs.add(log1);
            if (!"PENDING".equals(clc.getStatus())) {
                String action = "APPROVED".equals(clc.getStatus()) ? "审批通过" : "审批拒绝";
                // 查审批人信息
                String reviewerSql = "SELECT real_name AS name, avatar_url AS avatar FROM sys_user WHERE real_name LIKE '%" +
                    (clc.getReviewer() != null ? clc.getReviewer() : "") + "%' AND status=1 LIMIT 1";
                List<Map<String, Object>> reviewerList = jdbcTemplate.queryForList(reviewerSql);
                String reviewerAvatar = (!reviewerList.isEmpty() && reviewerList.get(0).get("avatar") != null)
                    ? String.valueOf(reviewerList.get(0).get("avatar")) : "/uploads/avatars/default-avatar.png";
                if ("".equals(reviewerAvatar)) reviewerAvatar = "/uploads/avatars/default-avatar.png";

                Map<String, Object> log2 = new HashMap<>();
                log2.put("user", clc.getReviewer() != null ? clc.getReviewer() : "管理员");
                log2.put("action", action + "了护理等级变更申请");
                log2.put("time", clc.getReviewTime() != null ? clc.getReviewTime().toString().replace("T", " ") : "");
                log2.put("avatar", reviewerAvatar);
                logs.add(log2);
            }
            detail.put("logs", logs);
            return BaseResponse.success(detail);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    // ====================== 行政查房 ======================
    @GetMapping("/admin-inspection/list")
    public BaseResponse<Map<String, Object>> listAdminInspection(
            @RequestParam(required = false) String inspector,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder countSql = new StringBuilder("SELECT COUNT(*) FROM res_admin_inspection WHERE 1=1");
            StringBuilder dataSql = new StringBuilder("SELECT id, inspect_date AS inspectDate, inspector, dept_name AS deptName, " +
                "elderly_name AS elderlyName, status, remark, created_at AS createdAt, " +
                "living_care_overview AS livingCareOverview, living_care_handling AS livingCareHandling, " +
                "medical_care_overview AS medicalCareOverview, medical_care_handling AS medicalCareHandling, " +
                "logistics_overview AS logisticsOverview, logistics_handling AS logisticsHandling, " +
                "safety_overview AS safetyOverview, safety_handling AS safetyHandling, suggestion " +
                "FROM res_admin_inspection WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (inspector != null && !inspector.isEmpty()) {
                dataSql.append(" AND inspector LIKE ?");
                countSql.append(" AND inspector LIKE ?");
                params.add("%" + inspector + "%");
            }
            if (startDate != null && !startDate.isEmpty()) {
                dataSql.append(" AND inspect_date >= ?");
                countSql.append(" AND inspect_date >= ?");
                params.add(startDate);
            }
            if (endDate != null && !endDate.isEmpty()) {
                dataSql.append(" AND inspect_date <= ?");
                countSql.append(" AND inspect_date <= ?");
                params.add(endDate);
            }
            dataSql.append(" ORDER BY inspect_date DESC LIMIT ? OFFSET ?");
            Integer total = jdbcTemplate.queryForObject(countSql.toString(), Integer.class, params.toArray());
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql.toString(), params.toArray());
            Map<String, Object> result = new HashMap<>();
            result.put("records", records);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @GetMapping("/admin-inspection/{id}")
    public BaseResponse<Map<String, Object>> getAdminInspection(@PathVariable Long id) {
        try {
            Map<String, Object> row = jdbcTemplate.queryForMap(
                "SELECT id, inspect_date AS inspectDate, inspector, dept_name AS deptName, elderly_id AS elderlyId, " +
                "elderly_name AS elderlyName, content, problem, rectify_measure AS rectifyMeasure, status, remark, " +
                "living_care_overview AS livingCareOverview, living_care_handling AS livingCareHandling, " +
                "medical_care_overview AS medicalCareOverview, medical_care_handling AS medicalCareHandling, " +
                "logistics_overview AS logisticsOverview, logistics_handling AS logisticsHandling, " +
                "safety_overview AS safetyOverview, safety_handling AS safetyHandling, suggestion, " +
                "created_at AS createdAt FROM res_admin_inspection WHERE id=?", id);
            return BaseResponse.success(row);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @PostMapping("/admin-inspection/save")
    public BaseResponse<Long> saveAdminInspection(@RequestBody Map<String, Object> body) {
        try {
            KeyHolder kh = new GeneratedKeyHolder();
            jdbcTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO res_admin_inspection (inspect_date, inspector, dept_name, elderly_name, status, remark, " +
                    "living_care_overview, living_care_handling, medical_care_overview, medical_care_handling, " +
                    "logistics_overview, logistics_handling, safety_overview, safety_handling, suggestion, creator_name) " +
                    "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, toStr(body.get("inspectDate")));
                ps.setString(2, toStr(body.get("inspector")));
                ps.setString(3, toStr(body.get("deptName")));
                ps.setString(4, toStr(body.get("elderlyName")));
                ps.setString(5, toStr(body.get("status")));
                ps.setString(6, toStr(body.get("remark")));
                ps.setString(7, toStr(body.get("livingCareOverview")));
                ps.setString(8, toStr(body.get("livingCareHandling")));
                ps.setString(9, toStr(body.get("medicalCareOverview")));
                ps.setString(10, toStr(body.get("medicalCareHandling")));
                ps.setString(11, toStr(body.get("logisticsOverview")));
                ps.setString(12, toStr(body.get("logisticsHandling")));
                ps.setString(13, toStr(body.get("safetyOverview")));
                ps.setString(14, toStr(body.get("safetyHandling")));
                ps.setString(15, toStr(body.get("suggestion")));
                ps.setString(16, toStr(body.get("creatorName")));
                return ps;
            }, kh);
            return BaseResponse.success(kh.getKey().longValue());
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }

    @PutMapping("/admin-inspection/update")
    public BaseResponse<Boolean> updateAdminInspection(@RequestBody Map<String, Object> body) {
        try {
            Object idObj = body.get("id");
            if (idObj == null) return BaseResponse.error(400, "缺少ID");
            jdbcTemplate.update(
                "UPDATE res_admin_inspection SET inspect_date=?, inspector=?, dept_name=?, elderly_name=?, status=?, remark=?, " +
                "living_care_overview=?, living_care_handling=?, medical_care_overview=?, medical_care_handling=?, " +
                "logistics_overview=?, logistics_handling=?, safety_overview=?, safety_handling=?, suggestion=? WHERE id=?",
                toStr(body.get("inspectDate")), toStr(body.get("inspector")), toStr(body.get("deptName")),
                toStr(body.get("elderlyName")), toStr(body.get("status")), toStr(body.get("remark")),
                toStr(body.get("livingCareOverview")), toStr(body.get("livingCareHandling")),
                toStr(body.get("medicalCareOverview")), toStr(body.get("medicalCareHandling")),
                toStr(body.get("logisticsOverview")), toStr(body.get("logisticsHandling")),
                toStr(body.get("safetyOverview")), toStr(body.get("safetyHandling")),
                toStr(body.get("suggestion")), Integer.parseInt(idObj.toString()));
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "更新失败: " + e.getMessage()); }
    }

    @DeleteMapping("/admin-inspection/{id}")
    public BaseResponse<Boolean> deleteAdminInspection(@PathVariable Integer id) {
        try { jdbcTemplate.update("DELETE FROM res_admin_inspection WHERE id=?", id); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "删除失败: " + e.getMessage()); }
    }

    /** 更新行政查房（POST 版，兼容前端） */
    @PostMapping("/admin-inspection/update")
    public BaseResponse<Boolean> updateAdminInspectionPost(@RequestParam Integer id, @RequestBody Map<String, Object> body) {
        body.put("id", id);
        return updateAdminInspection(body);
    }

    /** 删除行政查房（POST 版，兼容前端） */
    @PostMapping("/admin-inspection/delete")
    public BaseResponse<Boolean> deleteAdminInspectionPost(@RequestParam Integer id) {
        return deleteAdminInspection(id);
    }

    // ====================== 催收管理 ======================
    @GetMapping("/debt-collection/list")
    public BaseResponse<Map<String, Object>> listDebtCollection(@RequestParam(required = false) String elderlyName, @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            QueryWrapper<DebtCollection> qw = new QueryWrapper<>();
            if (elderlyName != null && !elderlyName.isEmpty()) qw.like("elderly_name", elderlyName);
            qw.orderByDesc("created_at");
            Page<DebtCollection> page = new Page<>(pageNum, pageSize);
            debtCollectionService.page(page, qw);
            Map<String, Object> result = new HashMap<>();
            result.put("list", page.getRecords());
            result.put("total", page.getTotal());
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }
    @PostMapping("/debt-collection/save")
    public BaseResponse<Long> saveDebtCollection(@RequestBody DebtCollection entity) {
        try { entity.setId(null); entity.setStatus("PENDING"); debtCollectionService.save(entity); return BaseResponse.success(entity.getId()); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }
    @PostMapping("/debt-collection/update")
    public BaseResponse<Boolean> updateDebtCollection(@RequestBody DebtCollection entity) {
        try { if (entity.getId() == null) return BaseResponse.error(400, "缺少ID"); debtCollectionService.updateById(entity); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "更新失败: " + e.getMessage()); }
    }
    @PostMapping("/debt-collection/delete")
    public BaseResponse<Boolean> deleteDebtCollection(@RequestParam Long id) {
        try { debtCollectionService.removeById(id); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "删除失败: " + e.getMessage()); }
    }

    // ====================== 入院费用核定管理 ======================
    @GetMapping("/admission-fee/list")
    public BaseResponse<Map<String, Object>> listAdmissionFee(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String status) {
        try {
            StringBuilder where = new StringBuilder(" WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (elderlyName != null && !elderlyName.trim().isEmpty()) {
                where.append(" AND f.elderly_name LIKE ?");
                params.add("%" + elderlyName.trim() + "%");
            }
            if (status != null && !status.trim().isEmpty()) {
                where.append(" AND f.status = ?");
                params.add(status.trim());
            }

            String countSql = "SELECT COUNT(*) FROM res_admission_fee f" + where;
            int total = jdbcTemplate.queryForObject(countSql, params.toArray(), Integer.class);

            String dataSql = "SELECT f.id, f.elderly_name AS elderlyName, f.gender, f.age, " +
                    "f.bed_no AS bedNo, f.check_in_date AS checkInDate, f.days, " +
                    "f.deposit, f.one_time_fee AS oneTimeFee, f.bed_fee AS bedFee, " +
                    "f.care_fee AS careFee, f.meal_fee AS mealFee, f.anding_deduction AS andingDeduction, " +
                    "f.total_amount AS totalAmount, f.status, f.settled_by AS settledBy, f.settled_at AS settledAt, " +
                    "f.id_card AS idCard, f.created_at AS createdAt " +
                    "FROM res_admission_fee f" + where +
                    " ORDER BY f.id DESC LIMIT ? OFFSET ?";
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, params.toArray());

            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("records", records);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @GetMapping("/admission-fee/{id}")
    public BaseResponse<Map<String, Object>> admissionFeeDetail(@PathVariable Long id) {
        try {
            String sql = "SELECT f.id, f.elderly_name AS elderlyName, f.gender, f.age, " +
                    "f.bed_no AS bedNo, f.check_in_date AS checkInDate, f.days, " +
                    "f.deposit, f.one_time_fee AS oneTimeFee, f.bed_fee AS bedFee, " +
                    "f.care_fee AS careFee, f.meal_fee AS mealFee, f.anding_deduction AS andingDeduction, " +
                    "f.total_amount AS totalAmount, f.status, f.settled_by AS settledBy, " +
                    "f.id_card AS idCard, f.settled_at AS settledAt, f.created_at AS createdAt, f.updated_at AS updatedAt " +
                    "FROM res_admission_fee f WHERE f.id=?";
            Map<String, Object> data = jdbcTemplate.queryForMap(sql, id);
            return BaseResponse.success(data);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @PutMapping("/admission-fee/settle")
    public BaseResponse<Boolean> settleAdmissionFee(@RequestBody Map<String, Object> body) {
        try {
            Long id = toLong(body.get("id"));
            if (id == null) return BaseResponse.error(400, "缺少id");
            String settledBy = toStr(body.get("settledBy"));
            if (settledBy == null || settledBy.trim().isEmpty()) settledBy = "管理员";
            jdbcTemplate.update(
                "UPDATE res_admission_fee SET status='PAID', settled_by=?, settled_at=NOW(), updated_at=NOW() WHERE id=?",
                settledBy, id);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "核定失败: " + e.getMessage()); }
    }

    @PostMapping("/admission-fee/save")
    public BaseResponse<Long> saveAdmissionFee(@RequestBody AdmissionFee entity) {
        try { entity.setId(null); if(entity.getStatus()==null) entity.setStatus("PENDING"); admissionFeeService.save(entity); return BaseResponse.success(entity.getId()); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }
    @PostMapping("/admission-fee/update")
    public BaseResponse<Boolean> updateAdmissionFee(@RequestBody AdmissionFee entity) {
        try { if (entity.getId() == null) return BaseResponse.error(400, "缺少ID"); admissionFeeService.updateById(entity); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "更新失败: " + e.getMessage()); }
    }
    @PostMapping("/admission-fee/delete")
    public BaseResponse<Boolean> deleteAdmissionFee(@RequestParam Long id) {
        try { admissionFeeService.removeById(id); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "删除失败: " + e.getMessage()); }
    }

    // ====================== 出院结算 ======================
    @GetMapping("/discharge-settlement/list")
    public BaseResponse<Map<String, Object>> listDischargeSettlement(
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder where = new StringBuilder(" WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (elderlyName != null && !elderlyName.trim().isEmpty()) {
                where.append(" AND f.elderly_name LIKE ?");
                params.add("%" + elderlyName.trim() + "%");
            }
            if (status != null && !status.trim().isEmpty()) {
                where.append(" AND f.status = ?");
                params.add(status.trim());
            }

            String countSql = "SELECT COUNT(*) FROM res_discharge_settlement f" + where;
            int total = jdbcTemplate.queryForObject(countSql, params.toArray(), Integer.class);

            String dataSql = "SELECT f.id, f.bed_no AS bedNo, f.room_no AS roomNo, " +
                    "f.elderly_name AS elderlyName, f.gender, f.id_card AS idCard, " +
                    "f.expected_discharge_date AS expectedDischargeDate, f.discharge_reason AS dischargeReason, " +
                    "f.status, f.refund_amount AS refundAmount, f.actual_refund AS actualRefund, " +
                    "f.discharge_date AS dischargeDate, f.settled_by AS settledBy, " +
                    "f.created_at AS createdAt " +
                    "FROM res_discharge_settlement f" + where +
                    " ORDER BY f.id DESC LIMIT ? OFFSET ?";
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, params.toArray());

            Map<String, Object> result = new HashMap<>();
            result.put("records", records);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @GetMapping("/discharge-settlement/{id}")
    public BaseResponse<Map<String, Object>> getDischargeSettlement(@PathVariable Long id) {
        try {
            String sql = "SELECT f.id, f.bed_no AS bedNo, f.room_no AS roomNo, " +
                    "f.elderly_name AS elderlyName, f.gender, f.id_card AS idCard, " +
                    "f.expected_discharge_date AS expectedDischargeDate, f.discharge_reason AS dischargeReason, " +
                    "f.status, f.total_cost AS totalCost, f.paid_amount AS paidAmount, " +
                    "f.refund_amount AS refundAmount, f.actual_refund AS actualRefund, " +
                    "f.discharge_date AS dischargeDate, f.settled_by AS settledBy, " +
                    "f.created_at AS createdAt, f.updated_at AS updatedAt " +
                    "FROM res_discharge_settlement f WHERE f.id=?";
            Map<String, Object> data = jdbcTemplate.queryForMap(sql, id);
            return BaseResponse.success(data);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @PutMapping("/discharge-settlement/settle")
    public BaseResponse<Boolean> settleDischargeSettlement(@RequestBody Map<String, Object> body) {
        try {
            Long id = toLong(body.get("id"));
            if (id == null) return BaseResponse.error(400, "缺少id");
            Double actualRefund = body.get("actualRefund") != null ? ((Number) body.get("actualRefund")).doubleValue() : null;
            jdbcTemplate.update(
                "UPDATE res_discharge_settlement SET status='SETTLED', actual_refund=?, settled_by='管理员', updated_at=NOW() WHERE id=?",
                actualRefund, id);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "结算失败: " + e.getMessage()); }
    }

    // ====================== 薪资福利结算 ======================
    @GetMapping("/salary-settlement/list")
    public BaseResponse<Map<String, Object>> listSalarySettlement(
            @RequestParam(required = false) String caregiverName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String idCard,
            @RequestParam(required = false) String settlementMonth,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder where = new StringBuilder(" WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (caregiverName != null && !caregiverName.isEmpty()) { where.append(" AND s.caregiver_name LIKE ?"); params.add("%" + caregiverName + "%"); }
            if (phone != null && !phone.isEmpty()) { where.append(" AND s.phone LIKE ?"); params.add("%" + phone + "%"); }
            if (idCard != null && !idCard.isEmpty()) { where.append(" AND s.id_card LIKE ?"); params.add("%" + idCard + "%"); }
            if (settlementMonth != null && !settlementMonth.isEmpty()) { where.append(" AND s.settlement_month = ?"); params.add(settlementMonth); }
            if (status != null && !status.isEmpty()) { where.append(" AND s.status = ?"); params.add(status); }

            String countSql = "SELECT COUNT(*) FROM res_salary_settlement s" + where;
            Integer total = jdbcTemplate.queryForObject(countSql, Integer.class, params.toArray());

            String dataSql = "SELECT s.id, s.caregiver_name AS caregiverName, s.phone, s.id_card AS idCard, " +
                    "s.settlement_month AS settlementMonth, s.total_salary AS totalSalary, " +
                    "s.pending_salary AS pendingSalary, s.status, s.avatar, " +
                    "s.settled_by AS settledBy, s.settled_at AS settledAt, s.created_at AS createdAt " +
                    "FROM res_salary_settlement s" + where +
                    " ORDER BY s.id DESC LIMIT ? OFFSET ?";
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, params.toArray());

            Map<String, Object> result = new HashMap<>();
            result.put("records", records);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @GetMapping("/salary-settlement/{id}")
    public BaseResponse<Map<String, Object>> getSalarySettlement(@PathVariable Long id) {
        try {
            String sql = "SELECT s.id, s.caregiver_name AS caregiverName, s.phone, s.id_card AS idCard, " +
                    "s.settlement_month AS settlementMonth, s.total_salary AS totalSalary, " +
                    "s.pending_salary AS pendingSalary, s.status, s.avatar, " +
                    "s.settled_by AS settledBy, s.settled_at AS settledAt " +
                    "FROM res_salary_settlement s WHERE s.id=?";
            Map<String, Object> data = jdbcTemplate.queryForMap(sql, id);

            // 每日明细
            String detailSql = "SELECT d.id, d.work_date AS workDate, d.points, d.daily_salary AS dailySalary " +
                    "FROM res_salary_daily_detail d WHERE d.caregiver_id=? ORDER BY d.work_date DESC";
            List<Map<String, Object>> details = jdbcTemplate.queryForList(detailSql, id);
            data.put("details", details);

            return BaseResponse.success(data);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @PutMapping("/salary-settlement/settle")
    public BaseResponse<Boolean> batchSettleSalary(@RequestBody Map<String, Object> body) {
        try {
            @SuppressWarnings("unchecked")
            List<Object> ids = (List<Object>) body.get("ids");
            if (ids == null || ids.isEmpty()) return BaseResponse.error(400, "请选择要结算的记录");
            for (Object oid : ids) {
                Long id = toLong(oid);
                if (id != null) {
                    jdbcTemplate.update(
                        "UPDATE res_salary_settlement SET status='SETTLED', settled_by='管理员', settled_at=NOW(), updated_at=NOW() WHERE id=?",
                        id);
                }
            }
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "结算失败: " + e.getMessage()); }
    }

    // ====================== 薪资福利（原有） ======================
    @GetMapping("/salary-welfare/list")
    public BaseResponse<Map<String, Object>> listSalaryWelfare(@RequestParam(required = false) String staffName, @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            QueryWrapper<SalaryWelfare> qw = new QueryWrapper<>();
            if (staffName != null && !staffName.isEmpty()) qw.like("staff_name", staffName);
            qw.orderByDesc("created_at");
            Page<SalaryWelfare> page = new Page<>(pageNum, pageSize);
            salaryWelfareService.page(page, qw);
            Map<String, Object> result = new HashMap<>();
            result.put("list", page.getRecords());
            result.put("total", page.getTotal());
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }
    @PostMapping("/salary-welfare/save")
    public BaseResponse<Long> saveSalaryWelfare(@RequestBody SalaryWelfare entity) {
        try { entity.setId(null); entity.setStatus("PENDING"); salaryWelfareService.save(entity); return BaseResponse.success(entity.getId()); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }
    @PostMapping("/salary-welfare/update")
    public BaseResponse<Boolean> updateSalaryWelfare(@RequestBody SalaryWelfare entity) {
        try { if (entity.getId() == null) return BaseResponse.error(400, "缺少ID"); salaryWelfareService.updateById(entity); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "更新失败: " + e.getMessage()); }
    }
    @PostMapping("/salary-welfare/delete")
    public BaseResponse<Boolean> deleteSalaryWelfare(@RequestParam Long id) {
        try { salaryWelfareService.removeById(id); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "删除失败: " + e.getMessage()); }
    }

    // ====================== 部门管理 ======================
    @GetMapping("/department/list")
    public BaseResponse<Map<String, Object>> listDepartment(@RequestParam(required = false) String deptName, @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            QueryWrapper<Department> qw = new QueryWrapper<>();
            if (deptName != null && !deptName.isEmpty()) qw.like("dept_name", deptName);
            qw.orderByAsc("sort").orderByDesc("created_at");
            Page<Department> page = new Page<>(pageNum, pageSize);
            departmentService.page(page, qw);
            Map<String, Object> result = new HashMap<>();
            result.put("list", page.getRecords());
            result.put("total", page.getTotal());
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }
    @PostMapping("/department/save")
    public BaseResponse<Long> saveDepartment(@RequestBody Department entity) {
        try { entity.setId(null); departmentService.save(entity); return BaseResponse.success(entity.getId()); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }
    @PostMapping("/department/update")
    public BaseResponse<Boolean> updateDepartment(@RequestBody Department entity) {
        try { if (entity.getId() == null) return BaseResponse.error(400, "缺少ID"); departmentService.updateById(entity); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "更新失败: " + e.getMessage()); }
    }
    @PostMapping("/department/delete")
    public BaseResponse<Boolean> deleteDepartment(@RequestParam Long id) {
        try { departmentService.removeById(id); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "删除失败: " + e.getMessage()); }
    }

    // ====================== 岗位管理 ======================
    @GetMapping("/post/list")
    public BaseResponse<Map<String, Object>> listPost(@RequestParam(required = false) String postName, @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            QueryWrapper<Post> qw = new QueryWrapper<>();
            if (postName != null && !postName.isEmpty()) qw.like("post_name", postName);
            qw.orderByAsc("sort").orderByDesc("created_at");
            Page<Post> page = new Page<>(pageNum, pageSize);
            postService.page(page, qw);
            Map<String, Object> result = new HashMap<>();
            result.put("list", page.getRecords());
            result.put("total", page.getTotal());
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }
    @PostMapping("/post/save")
    public BaseResponse<Long> savePost(@RequestBody Post entity) {
        try { entity.setId(null); postService.save(entity); return BaseResponse.success(entity.getId()); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }
    @PostMapping("/post/update")
    public BaseResponse<Boolean> updatePost(@RequestBody Post entity) {
        try { if (entity.getId() == null) return BaseResponse.error(400, "缺少ID"); postService.updateById(entity); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "更新失败: " + e.getMessage()); }
    }
    @PostMapping("/post/delete")
    public BaseResponse<Boolean> deletePost(@RequestParam Long id) {
        try { postService.removeById(id); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "删除失败: " + e.getMessage()); }
    }

    // ====================== 护工薪资管理 ======================
    @GetMapping("/caregiver-salary/list")
    public BaseResponse<Map<String, Object>> listCaregiverSalary(@RequestParam(required = false) String caregiverName, @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            QueryWrapper<CaregiverSalary> qw = new QueryWrapper<>();
            if (caregiverName != null && !caregiverName.isEmpty()) qw.like("caregiver_name", caregiverName);
            qw.orderByDesc("created_at");
            Page<CaregiverSalary> page = new Page<>(pageNum, pageSize);
            caregiverSalaryService.page(page, qw);
            Map<String, Object> result = new HashMap<>();
            result.put("list", page.getRecords());
            result.put("total", page.getTotal());
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }
    @PostMapping("/caregiver-salary/save")
    public BaseResponse<Long> saveCaregiverSalary(@RequestBody CaregiverSalary entity) {
        try { entity.setId(null); entity.setStatus("PENDING"); caregiverSalaryService.save(entity); return BaseResponse.success(entity.getId()); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }
    @PostMapping("/caregiver-salary/update")
    public BaseResponse<Boolean> updateCaregiverSalary(@RequestBody CaregiverSalary entity) {
        try { if (entity.getId() == null) return BaseResponse.error(400, "缺少ID"); caregiverSalaryService.updateById(entity); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "更新失败: " + e.getMessage()); }
    }
    @PostMapping("/caregiver-salary/delete")
    public BaseResponse<Boolean> deleteCaregiverSalary(@RequestParam Long id) {
        try { caregiverSalaryService.removeById(id); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "删除失败: " + e.getMessage()); }
    }

    // ====================== 任务奖励设置 ======================
    @GetMapping("/task-reward/list")
    public BaseResponse<Map<String, Object>> listTaskReward(@RequestParam(required = false) String taskName, @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            QueryWrapper<TaskReward> qw = new QueryWrapper<>();
            if (taskName != null && !taskName.isEmpty()) qw.like("task_name", taskName);
            qw.orderByDesc("created_at");
            Page<TaskReward> page = new Page<>(pageNum, pageSize);
            taskRewardService.page(page, qw);
            Map<String, Object> result = new HashMap<>();
            result.put("list", page.getRecords());
            result.put("total", page.getTotal());
            return BaseResponse.success(result);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }
    @PostMapping("/task-reward/save")
    public BaseResponse<Long> saveTaskReward(@RequestBody TaskReward entity) {
        try { entity.setId(null); taskRewardService.save(entity); return BaseResponse.success(entity.getId()); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }
    @PostMapping("/task-reward/update")
    public BaseResponse<Boolean> updateTaskReward(@RequestBody TaskReward entity) {
        try { if (entity.getId() == null) return BaseResponse.error(400, "缺少ID"); taskRewardService.updateById(entity); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "更新失败: " + e.getMessage()); }
    }
    @PostMapping("/task-reward/delete")
    public BaseResponse<Boolean> deleteTaskReward(@RequestParam Long id) {
        try { taskRewardService.removeById(id); return BaseResponse.success(true); }
        catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "删除失败: " + e.getMessage()); }
    }

    // ====================== 任务奖励积分设置（新） ======================
    @GetMapping("/task-reward-config/list")
    public BaseResponse<List<Map<String, Object>>> listTaskRewardConfig() {
        try {
            List<Map<String, Object>> list = jdbcTemplate.queryForList(
                "SELECT id, task_name AS taskName, reward_points AS rewardPoints, sort_order AS sortOrder FROM res_task_reward_config ORDER BY sort_order");
            return BaseResponse.success(list);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @PostMapping("/task-reward-config/save")
    public BaseResponse<Boolean> saveTaskRewardConfig(@RequestBody List<Map<String, Object>> items) {
        try {
            for (Map<String, Object> item : items) {
                Integer id = toInt(item.get("id"));
                Integer points = toInt(item.get("rewardPoints"));
                jdbcTemplate.update("UPDATE res_task_reward_config SET reward_points = ? WHERE id = ?", points, id);
            }
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }

    // ====================== 积分汇率设置 ======================
    @GetMapping("/points-rate/get")
    public BaseResponse<Map<String, Object>> getPointsRate() {
        try {
            Map<String, Object> rate = jdbcTemplate.queryForMap(
                "SELECT id, points_to_rmb AS pointsToRmb FROM res_points_rate_config WHERE id = 1");
            return BaseResponse.success(rate);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "查询失败: " + e.getMessage()); }
    }

    @PostMapping("/points-rate/save")
    public BaseResponse<Boolean> savePointsRate(@RequestBody Map<String, Object> body) {
        try {
            Double rate = body.get("pointsToRmb") != null ? ((Number) body.get("pointsToRmb")).doubleValue() : 1.0;
            jdbcTemplate.update("UPDATE res_points_rate_config SET points_to_rmb = ? WHERE id = 1", rate);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "保存失败: " + e.getMessage()); }
    }

    // ====================== 床位更换申请审批（复用 nrs_bed_transfer） ======================
    @PostMapping("/bed-change/approve")
    public BaseResponse<Boolean> approveBedChange(@RequestParam Long id) {
        try {
            jdbcTemplate.update("UPDATE nrs_bed_transfer SET status = 1 WHERE transfer_id = ?", id);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "审批失败: " + e.getMessage()); }
    }
    @PostMapping("/bed-change/reject")
    public BaseResponse<Boolean> rejectBedChange(@RequestParam Long id) {
        try {
            jdbcTemplate.update("UPDATE nrs_bed_transfer SET status = 2 WHERE transfer_id = ?", id);
            return BaseResponse.success(true);
        } catch (Exception e) { e.printStackTrace(); return BaseResponse.error(500, "审批失败: " + e.getMessage()); }
    }

    @GetMapping("/bed-change/{id}")
    public BaseResponse<Map<String, Object>> getBedChangeDetail(@PathVariable Long id) {
        try {
            String sql =
                "SELECT bt.transfer_id AS changeId, bt.elderly_id AS elderlyId, " +
                "re.elderly_name AS elderlyName, re.gender AS gender, re.id_card AS idCard, " +
                "re.phone AS phone, re.address_before AS address, re.profile_photo AS avatar, " +
                "re.birthday, re.age, re.marital_status AS maritalStatus, " +
                "re.emergency_contact AS emergencyContact, re.emergency_phone AS emergencyPhone, " +
                "re.check_in_date AS checkInDate, re.caregiver_name AS caregiverName, " +
                "re.care_level_id AS careLevelId, " +
                "re.origin_place AS originPlace, re.household_address AS householdAddress, " +
                "re.nation AS nation, re.political_status AS politicalStatus, " +
                "re.social_security_no AS socialSecurityNo, re.education_level AS educationLevel, " +
                "re.highest_degree AS highestDegree, " +
                "fb1.bed_no AS originalBed, fb1.room_no AS originalRoom, " +
                "fb2.bed_no AS targetBed, fb2.room_no AS targetRoom, " +
                "bt.to_bed_id AS toBedId, su.real_name AS applicantName, " +
                "bt.transfer_date AS applyDate, bt.status AS status, " +
                "bt.transfer_reason AS reason, bt.remark AS remark, " +
                "bt.created_at AS createdAt " +
                "FROM nrs_bed_transfer bt " +
                "LEFT JOIN res_elderly re ON bt.elderly_id = re.elderly_id " +
                "LEFT JOIN fac_bed fb1 ON bt.from_bed_id = fb1.bed_id " +
                "LEFT JOIN fac_bed fb2 ON bt.to_bed_id = fb2.bed_id " +
                "LEFT JOIN sys_user su ON bt.handler_id = su.user_id " +
                "WHERE bt.transfer_id = ?";
            Map<String, Object> detail = jdbcTemplate.queryForMap(sql, id);

            // 审批流程
            List<Map<String, Object>> flow = new ArrayList<>();
            String[] approvers = {"张晓燕", "李梅", "汪峰"};
            String[] avatars = {"/uploads/avatars/f1.png", "/uploads/avatars/f2.png", "/uploads/avatars/m4.png"};
            int st = ((Number) detail.get("status")).intValue();
            for (int i = 0; i < approvers.length; i++) {
                Map<String, Object> node = new HashMap<>();
                node.put("name", approvers[i]);
                node.put("avatar", avatars[i]);
                if (st == 0) { node.put("done", false); }
                else if (st == 1) { node.put("done", true); }
                else { node.put("done", i == 0); }
                flow.add(node);
            }
            detail.put("approvalFlow", flow);

            // 日志
            List<Map<String, Object>> logs = new ArrayList<>();
            Map<String, Object> log1 = new HashMap<>();
            log1.put("time", detail.get("createdAt"));
            log1.put("avatar", detail.get("avatar"));
            log1.put("user", detail.get("applicantName"));
            log1.put("action", "提交了床位更换申请");
            logs.add(log1);
            if (st != 0) {
                Map<String, Object> log2 = new HashMap<>();
                log2.put("time", detail.get("createdAt"));
                log2.put("avatar", "/uploads/avatars/m3.png");
                log2.put("user", "管理员");
                log2.put("action", st == 1 ? "审批通过" : "审批拒绝");
                logs.add(log2);
            }
            detail.put("logs", logs);

            return BaseResponse.success(detail);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ==================== 推荐人管理 ====================

    @GetMapping("/recommender/list")
    public BaseResponse<Map<String, Object>> listRecommenders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String organization) {
        try {
            ensureTable("res_referrer",
                "referrer_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(50) NOT NULL COMMENT '姓名', " +
                "gender VARCHAR(10) DEFAULT '男' COMMENT '性别', " +
                "phone VARCHAR(20) COMMENT '联系方式', " +
                "organization VARCHAR(100) COMMENT '所属组织', " +
                "referral_count INT DEFAULT 0 COMMENT '推荐人次', " +
                "points INT DEFAULT 0 COMMENT '推荐积分', " +
                "creator_name VARCHAR(50) COMMENT '创建人', " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            StringBuilder where = new StringBuilder(" WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (name != null && !name.trim().isEmpty()) {
                where.append(" AND r.name LIKE ?");
                params.add("%" + name.trim() + "%");
            }
            if (phone != null && !phone.trim().isEmpty()) {
                where.append(" AND r.phone LIKE ?");
                params.add("%" + phone.trim() + "%");
            }
            if (organization != null && !organization.trim().isEmpty()) {
                where.append(" AND (r.organization LIKE ? OR p.org_name LIKE ?)");
                params.add("%" + organization.trim() + "%");
                params.add("%" + organization.trim() + "%");
            }

            int total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM res_referrer r LEFT JOIN res_partner_org p ON r.org_id = p.id" + where, Integer.class, params.toArray());

            String dataSql =
                "SELECT r.referrer_id AS referrerId, r.name, r.gender, r.phone, r.organization, " +
                "r.org_id AS orgId, p.org_name AS orgName, " +
                "r.referral_count AS referralCount, r.points, r.creator_name AS creatorName, " +
                "DATE_FORMAT(r.created_at, '%Y-%m-%d %H:%i') AS createdAt " +
                "FROM res_referrer r LEFT JOIN res_partner_org p ON r.org_id = p.id" + where +
                " ORDER BY r.referrer_id DESC LIMIT ? OFFSET ?";
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);

            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, params.toArray());
            Map<String, Object> result = new HashMap<>();
            result.put("records", records);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/recommender")
    public BaseResponse<Long> saveRecommender(@RequestBody Map<String, Object> body) {
        try {
            ensureTable("res_referrer",
                "referrer_id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(50) NOT NULL, gender VARCHAR(10) DEFAULT '男', " +
                "phone VARCHAR(20), organization VARCHAR(100), " +
                "referral_count INT DEFAULT 0, points INT DEFAULT 0, " +
                "creator_name VARCHAR(50), created_at DATETIME DEFAULT CURRENT_TIMESTAMP");

            String name = toStr(body.get("name"));
            if (name == null || name.isEmpty()) return BaseResponse.error(400, "姓名不能为空");
            jdbcTemplate.update(
                "INSERT INTO res_referrer (name, gender, phone, organization, org_id, referral_count, points, creator_name) VALUES (?,?,?,?,?,0,0,?)",
                name, toStr(body.get("gender")) != null ? toStr(body.get("gender")) : "男", toStr(body.get("phone")),
                toStr(body.get("organization")), body.get("orgId") != null ? Integer.valueOf(body.get("orgId").toString()) : null,
                "管理员");

            Long id = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
            return BaseResponse.success(id);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @PutMapping("/recommender/{id}")
    public BaseResponse<Boolean> updateRecommender(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        try {
            String name = toStr(body.get("name"));
            if (name == null || name.isEmpty()) return BaseResponse.error(400, "姓名不能为空");
            jdbcTemplate.update(
                "UPDATE res_referrer SET name=?, gender=?, phone=?, organization=?, org_id=? WHERE referrer_id=?",
                name, toStr(body.get("gender")) != null ? toStr(body.get("gender")) : "男", toStr(body.get("phone")),
                toStr(body.get("organization")),
                body.get("orgId") != null ? Integer.valueOf(body.get("orgId").toString()) : null, id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/recommender/{id}")
    public BaseResponse<Boolean> deleteRecommender(@PathVariable Integer id) {
        try {
            jdbcTemplate.update("DELETE FROM res_referrer WHERE referrer_id=?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 合作组织管理 ====================

    @GetMapping("/partner-org/list")
    public BaseResponse<Map<String, Object>> listPartnerOrgs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orgName,
            @RequestParam(required = false) String orgType) {
        try {
            StringBuilder where = new StringBuilder(" WHERE 1=1 ");
            List<Object> params = new ArrayList<>();
            if (orgName != null && !orgName.trim().isEmpty()) {
                where.append(" AND p.org_name LIKE ?");
                params.add("%" + orgName.trim() + "%");
            }
            if (orgType != null && !orgType.trim().isEmpty()) {
                where.append(" AND p.org_type LIKE ?");
                params.add("%" + orgType.trim() + "%");
            }
            String countSql = "SELECT COUNT(*) FROM res_partner_org p" + where;
            int total = jdbcTemplate.queryForObject(countSql, Integer.class, params.toArray());
            String dataSql = "SELECT p.id AS partnerOrgId, p.org_name AS orgName, p.org_type AS orgType, " +
                "p.contact_name AS contactName, p.contact_phone AS contactPhone, " +
                "(SELECT COALESCE(SUM(r.referral_count), 0) FROM res_referrer r WHERE r.org_id = p.id) AS referralCount, " +
                "(SELECT COALESCE(SUM(r.points), 0) FROM res_referrer r WHERE r.org_id = p.id) AS points, " +
                "IFNULL(p.points_per_referral,0) AS pointsPerReferral, p.creator_name AS creatorName, " +
                "p.created_at AS createdAt FROM res_partner_org p" +
                where.toString() + " ORDER BY p.id DESC LIMIT ? OFFSET ?";
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, params.toArray());
            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("records", records);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/partner-org")
    public BaseResponse<Boolean> savePartnerOrg(@RequestBody Map<String, Object> body) {
        try {
            String name = toStr(body.get("orgName"));
            jdbcTemplate.update(
                "INSERT INTO res_partner_org (org_name, org_type, contact_name, contact_phone, referral_count, points, creator_name) VALUES (?,?,?,?,0,0,?)",
                name, toStr(body.get("orgType")), toStr(body.get("contactName")),
                toStr(body.get("contactPhone")), "管理员");
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "新增失败: " + e.getMessage());
        }
    }

    @PutMapping("/partner-org/{id}")
    public BaseResponse<Boolean> updatePartnerOrg(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        try {
            jdbcTemplate.update(
                "UPDATE res_partner_org SET org_name=?, org_type=?, contact_name=?, contact_phone=? WHERE id=?",
                toStr(body.get("orgName")), toStr(body.get("orgType")),
                toStr(body.get("contactName")), toStr(body.get("contactPhone")), id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @PutMapping("/partner-org/points")
    public BaseResponse<Boolean> setPointsPerReferral(@RequestBody Map<String, Object> body) {
        try {
            Integer points = ((Number) body.get("pointsPerReferral")).intValue();
            jdbcTemplate.update("UPDATE res_partner_org SET points_per_referral=?", points);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "设置失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/partner-org/{id}")
    public BaseResponse<Boolean> deletePartnerOrg(@PathVariable Integer id) {
        try {
            jdbcTemplate.update("DELETE FROM res_partner_org WHERE id=?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 投诉建议管理 ====================

    @GetMapping("/complaint-suggestion/list")
    public BaseResponse<Map<String, Object>> listComplaintSuggestions(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String submitterName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long elderlyId) {
        try {
            StringBuilder where = new StringBuilder(" WHERE 1=1 ");
            List<Object> params = new ArrayList<>();
            if (type != null && !type.trim().isEmpty()) {
                where.append(" AND c.type=?");
                params.add(type.trim());
            }
            if (submitterName != null && !submitterName.trim().isEmpty()) {
                where.append(" AND c.submitter_name LIKE ?");
                params.add("%" + submitterName.trim() + "%");
            }
            if (status != null && !status.trim().isEmpty()) {
                where.append(" AND c.status=?");
                params.add(status.trim());
            }
            if (elderlyId != null) {
                where.append(" AND c.elderly_id=?");
                params.add(elderlyId);
            }
            String countSql = "SELECT COUNT(*) FROM res_complaint_suggestion c" + where;
            int total = jdbcTemplate.queryForObject(countSql, Integer.class, params.toArray());
            String dataSql = "SELECT c.id AS id, c.type AS type, c.channel AS channel, c.submitter_name AS submitterName, " +
                "c.phone AS phone, c.title AS title, c.content AS content, " +
                "c.images AS images, " +
                "c.elderly_id AS elderlyId, " +
                "c.status AS status, c.handler_name AS handlerName, " +
                "c.handle_result AS handleResult, c.reply_content AS replyContent, " +
                "c.creator_name AS creatorName, c.created_at AS createdAt, " +
                "c.handled_at AS handledAt FROM res_complaint_suggestion c" +
                where.toString() + " ORDER BY c.id DESC LIMIT ? OFFSET ?";
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, params.toArray());
            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("records", records);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/complaint-suggestion")
    public BaseResponse<Boolean> saveComplaintSuggestion(@RequestBody Map<String, Object> body) {
        try {
            String type = toStr(body.get("type"));
            String name = toStr(body.get("submitterName"));
            String phone = toStr(body.get("phone"));
            String title = toStr(body.get("title"));
            String content = toStr(body.get("content"));
            String images = body.get("images") != null ? body.get("images").toString() : "[]";
            Long elderlyId = body.get("elderlyId") != null ? Long.valueOf(String.valueOf(body.get("elderlyId"))) : null;
            jdbcTemplate.update(
                "INSERT INTO res_complaint_suggestion (type, submitter_name, phone, title, content, status, creator_name, images, elderly_id) VALUES (?,?,?,?,?,'PENDING',?,?,?)",
                type, name, phone, title, content, toStr(body.get("creatorName")), images, elderlyId);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "新增失败: " + e.getMessage());
        }
    }

    @PutMapping("/complaint-suggestion/{id}")
    public BaseResponse<Boolean> updateComplaintSuggestion(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        try {
            StringBuilder sql = new StringBuilder("UPDATE res_complaint_suggestion SET ");
            List<Object> params = new ArrayList<>();
            if (body.containsKey("type")) { sql.append("type=?,"); params.add(toStr(body.get("type"))); }
            if (body.containsKey("submitterName")) { sql.append("submitter_name=?,"); params.add(toStr(body.get("submitterName"))); }
            if (body.containsKey("phone")) { sql.append("phone=?,"); params.add(toStr(body.get("phone"))); }
            if (body.containsKey("title")) { sql.append("title=?,"); params.add(toStr(body.get("title"))); }
            if (body.containsKey("content")) { sql.append("content=?,"); params.add(toStr(body.get("content"))); }
            if (body.containsKey("images")) { sql.append("images=?,"); params.add(toStr(body.get("images"))); }
            if (body.containsKey("status")) { sql.append("status=?,"); params.add(toStr(body.get("status"))); }
            if (body.containsKey("handlerName")) { sql.append("handler_name=?,"); params.add(toStr(body.get("handlerName"))); }
            if (body.containsKey("handleResult")) { sql.append("handle_result=?,"); params.add(toStr(body.get("handleResult"))); }
            if (body.containsKey("replyContent")) { sql.append("reply_content=?,"); params.add(toStr(body.get("replyContent"))); }
            if (params.isEmpty()) return BaseResponse.success(true);
            sql.setLength(sql.length() - 1);
            sql.append(" WHERE id=?");
            params.add(id);
            jdbcTemplate.update(sql.toString(), params.toArray());
            String newStatus = toStr(body.get("status"));
            if ("RESOLVED".equals(newStatus) || "REJECTED".equals(newStatus)) {
                jdbcTemplate.update("UPDATE res_complaint_suggestion SET handled_at=NOW() WHERE id=?", id);
            }
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/complaint-suggestion/{id}")
    public BaseResponse<Boolean> deleteComplaintSuggestion(@PathVariable Integer id) {
        try {
            jdbcTemplate.update("DELETE FROM res_complaint_suggestion WHERE id=?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    /** 更新投诉建议（POST 版，兼容前端） */
    @PostMapping("/complaint-suggestion/update")
    public BaseResponse<Boolean> updateComplaintSuggestionPost(@RequestParam Integer id, @RequestBody Map<String, Object> body) {
        return updateComplaintSuggestion(id, body);
    }

    /** 删除投诉建议（POST 版，兼容前端） */
    @PostMapping("/complaint-suggestion/delete")
    public BaseResponse<Boolean> deleteComplaintSuggestionPost(@RequestParam Integer id) {
        return deleteComplaintSuggestion(id);
    }

    // ==================== 催收管理 ====================

    @GetMapping("/collection/list")
    public BaseResponse<Map<String, Object>> collectionList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String elderlyName,
            @RequestParam(required = false) String billingMonth,
            @RequestParam(required = false) String status) {
        try {
            StringBuilder where = new StringBuilder(" WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (elderlyName != null && !elderlyName.trim().isEmpty()) {
                where.append(" AND c.elderly_name LIKE ?");
                params.add("%" + elderlyName.trim() + "%");
            }
            if (billingMonth != null && !billingMonth.trim().isEmpty()) {
                where.append(" AND c.billing_month = ?");
                params.add(billingMonth.trim());
            }
            if (status != null && !status.trim().isEmpty()) {
                where.append(" AND c.status = ?");
                params.add(status.trim());
            }

            String countSql = "SELECT COUNT(*) FROM res_collection c" + where;
            int total = jdbcTemplate.queryForObject(countSql, params.toArray(), Integer.class);

            String dataSql = "SELECT c.id, c.elderly_name AS elderlyName, c.bed_no AS bedNo, " +
                    "c.check_in_date AS checkInDate, c.billing_month AS billingMonth, c.days, " +
                    "c.bed_fee AS bedFee, c.nursing_fee AS nursingFee, c.meal_fee AS mealFee, " +
                    "c.long_care_deduction AS longCareDeduction, c.total_amount AS totalAmount, " +
                    "c.paid_amount AS paidAmount, c.deduction_input AS deductionInput, " +
                    "c.status, c.creator_name AS creatorName, c.created_at AS createdAt " +
                    "FROM res_collection c" + where +
                    " ORDER BY c.id DESC LIMIT ? OFFSET ?";
            params.add(pageSize);
            params.add((pageNum - 1) * pageSize);
            List<Map<String, Object>> records = jdbcTemplate.queryForList(dataSql, params.toArray());

            Map<String, Object> result = new HashMap<>();
            result.put("total", total);
            result.put("records", records);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/collection/{id}")
    public BaseResponse<Map<String, Object>> collectionDetail(@PathVariable Integer id) {
        try {
            String sql = "SELECT c.id, c.elderly_name AS elderlyName, c.bed_no AS bedNo, " +
                    "c.check_in_date AS checkInDate, c.billing_month AS billingMonth, c.days, " +
                    "c.bed_fee AS bedFee, c.nursing_fee AS nursingFee, c.meal_fee AS mealFee, " +
                    "c.long_care_deduction AS longCareDeduction, c.total_amount AS totalAmount, " +
                    "c.paid_amount AS paidAmount, c.deduction_input AS deductionInput, " +
                    "c.status, c.creator_name AS creatorName, c.created_at AS createdAt, c.updated_at AS updatedAt " +
                    "FROM res_collection c WHERE c.id=?";
            Map<String, Object> data = jdbcTemplate.queryForMap(sql, id);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PutMapping("/collection/settle")
    public BaseResponse<Boolean> settleCollection(@RequestBody Map<String, Object> body) {
        try {
            Integer id = toInt(body.get("id"));
            if (id == null) return BaseResponse.error(400, "缺少id");
            String deductionStr = toStr(body.get("deductionInput"));
            double deduction = 0;
            try { deduction = Double.parseDouble(deductionStr); } catch (Exception ignored) {}

            // 查原数据
            Map<String, Object> row = jdbcTemplate.queryForMap("SELECT total_amount FROM res_collection WHERE id=?", id);
            double total = ((Number)row.get("total_amount")).doubleValue();

            // 更新
            jdbcTemplate.update(
                "UPDATE res_collection SET deduction_input=?, paid_amount=?, status='PAID', updated_at=NOW() WHERE id=?",
                deduction, total - deduction, id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "结算失败: " + e.getMessage());
        }
    }

    // ==================== 老人日常记录 ====================

    @GetMapping("/daily-record/list")
    public BaseResponse<List<Map<String, Object>>> dailyRecordList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String recordType) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT d.id, d.elderly_id AS elderlyId, d.elderly_name AS elderlyName, " +
                "d.gender, d.floor_no AS floorNo, d.bed_no AS bedNo, " +
                "d.record_type AS recordType, d.content, d.record_date AS recordDate, " +
                "d.operator_name AS operatorName, d.create_time AS createTime, " +
                "e.profile_photo AS avatarUrl " +
                "FROM daily_record d LEFT JOIN res_elderly e ON d.elderly_id = e.elderly_id WHERE d.org_id=1 ");
            List<Object> params = new ArrayList<>();
            if (keyword != null && !keyword.isEmpty()) {
                sql.append("AND d.elderly_name LIKE ? ");
                params.add("%" + keyword + "%");
            }
            if (recordType != null && !recordType.isEmpty()) {
                sql.append("AND d.record_type = ? ");
                params.add(recordType);
            }
            sql.append("ORDER BY d.create_time DESC");
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/daily-record/{id}")
    public BaseResponse<Map<String, Object>> dailyRecordDetail(@PathVariable Integer id) {
        try {
            String sql =
                "SELECT d.id, d.elderly_id AS elderlyId, d.elderly_name AS elderlyName, " +
                "d.gender, d.floor_no AS floorNo, d.bed_no AS bedNo, " +
                "d.record_type AS recordType, d.content, d.record_date AS recordDate, " +
                "d.operator_name AS operatorName, d.create_time AS createTime " +
                "FROM daily_record d WHERE d.id=?";
            Map<String, Object> data = jdbcTemplate.queryForMap(sql, id);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/daily-record/save")
    public BaseResponse<Boolean> saveDailyRecord(@RequestBody Map<String, Object> body) {
        try {
            Integer orgId = toInt(body.get("orgId"));
            Integer elderlyId = toInt(body.get("elderlyId"));
            String elderlyName = toStr(body.get("elderlyName"));
            String floorNo = toStr(body.get("floorNo"));
            String bedNo = toStr(body.get("bedNo"));
            String recordType = toStr(body.get("recordType"));
            String content = toStr(body.get("content"));
            String recordDate = toStr(body.get("recordDate"));
            String operatorName = toStr(body.get("operatorName"));

            jdbcTemplate.update(
                "INSERT INTO daily_record (org_id, elderly_id, elderly_name, floor_no, bed_no, record_type, content, record_date, operator_name) VALUES (?,?,?,?,?,?,?,?,?)",
                orgId != null ? orgId : 1, elderlyId, elderlyName, floorNo, bedNo,
                recordType, content, recordDate, operatorName);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    @PostMapping("/daily-record/delete")
    public BaseResponse<Boolean> deleteDailyRecord(@RequestParam Integer id) {
        try {
            jdbcTemplate.update("DELETE FROM daily_record WHERE id=?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 修改密码 ====================

    @PostMapping("/change-password")
    public BaseResponse<Boolean> changePassword(@RequestBody Map<String, Object> body) {
        try {
            Long userId = body.get("userId") != null ? ((Number) body.get("userId")).longValue() : null;
            String newPassword = toStr(body.get("newPassword"));
            if (userId == null || userId <= 0) {
                return BaseResponse.error(400, "用户ID不能为空");
            }
            if (newPassword == null || newPassword.length() < 6) {
                return BaseResponse.error(400, "新密码至少6位");
            }
            int rows = jdbcTemplate.update(
                "UPDATE sys_user SET password_hash = ?, updated_at = NOW() WHERE user_id = ?",
                newPassword, userId);
            if (rows == 0) {
                return BaseResponse.error(404, "用户不存在");
            }
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "修改失败: " + e.getMessage());
        }
    }

    // ==================== 护工消息中心 ====================

    @GetMapping("/caregiver-messages/summary")
    public BaseResponse<Map<String, Object>> caregiverMessageSummary(
            @RequestParam(required = false) Integer caregiverId) {
        try {
            Map<String, Object> result = new HashMap<>();

            // 洗衣通知：最近未处理的洗衣记录
            String laundrySql =
                "SELECT COUNT(*) AS cnt, " +
                "(SELECT item_types FROM act_laundry WHERE status IN ('PENDING','WASHING') ORDER BY created_at DESC LIMIT 1) AS latestItem " +
                "FROM act_laundry WHERE status IN ('PENDING','WASHING')";
            Map<String, Object> laundry = jdbcTemplate.queryForMap(laundrySql);
            result.put("laundry", laundry);

            // 交接通知：最近的交接记录
            String handoverSql =
                "SELECT COUNT(*) AS cnt, " +
                "(SELECT CONCAT(submitter_name,' 提交了',handover_name,'申请') FROM dty_handover ORDER BY created_at DESC LIMIT 1) AS latestDesc " +
                "FROM dty_handover WHERE status = 0";
            Map<String, Object> handover = jdbcTemplate.queryForMap(handoverSql);
            result.put("handover", handover);

            // 任务提醒（sys_message 中 TASK 类）
            Long receiverId = caregiverId != null ? caregiverId.longValue() : 8L;
            String taskSql = "SELECT COUNT(*) AS cnt FROM sys_message WHERE receiver_id=? AND msg_type='TASK' AND is_read=0";
            int taskUnread = jdbcTemplate.queryForObject(taskSql, Integer.class, receiverId);

            String taskLatestSql = "SELECT msg_title FROM sys_message WHERE receiver_id=? AND msg_type='TASK' ORDER BY created_at DESC LIMIT 1";
            String taskLatest = null;
            try { taskLatest = jdbcTemplate.queryForObject(taskLatestSql, String.class, receiverId); } catch(Exception e) {}
            Map<String, Object> taskInfo = new HashMap<>();
            taskInfo.put("cnt", taskUnread);
            taskInfo.put("latestTitle", taskLatest);
            result.put("task", taskInfo);

            // 告警消息（WARNING 类）
            String alertSql = "SELECT COUNT(*) AS cnt FROM sys_message WHERE receiver_id=? AND msg_type='WARNING' AND is_read=0";
            int alertUnread = jdbcTemplate.queryForObject(alertSql, Integer.class, receiverId);
            String alertLatestSql = "SELECT msg_title FROM sys_message WHERE receiver_id=? AND msg_type='WARNING' ORDER BY created_at DESC LIMIT 1";
            String alertLatest = null;
            try { alertLatest = jdbcTemplate.queryForObject(alertLatestSql, String.class, receiverId); } catch(Exception e) {}
            Map<String, Object> alertInfo = new HashMap<>();
            alertInfo.put("cnt", alertUnread);
            alertInfo.put("latestTitle", alertLatest);
            result.put("alert", alertInfo);

            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/caregiver-messages/laundry")
    public BaseResponse<List<Map<String, Object>>> caregiverLaundryMessages() {
        try {
            String sql =
                "SELECT l.laundry_id AS id, l.item_types AS itemTypes, l.status, " +
                "e.elderly_name AS elderlyName, l.created_at AS createdAt, " +
                "CASE l.status " +
                "  WHEN 'PENDING' THEN 'PENDING' " +
                "  WHEN 'WASHING' THEN 'WASHING' " +
                "  WHEN 'RETURNED' THEN 'RETURNED' " +
                "  ELSE l.status END AS statusText " +
                "FROM act_laundry l " +
                "LEFT JOIN res_elderly e ON l.elderly_id = e.elderly_id " +
                "ORDER BY l.created_at DESC LIMIT 50";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/caregiver-messages/handover")
    public BaseResponse<List<Map<String, Object>>> caregiverHandoverMessages() {
        try {
            String sql =
                "SELECT h.handover_id AS id, h.handover_name AS handoverName, " +
                "h.submitter_name AS submitterName, h.receiver_name AS receiverName, " +
                "h.task_count AS taskCount, h.status, h.submit_time AS submitTime, " +
                "CONCAT(h.submitter_name, '提交了任务交接申请，请尽快确认处理！') AS content " +
                "FROM dty_handover h " +
                "ORDER BY h.created_at DESC LIMIT 50";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ==================== 护工任务管理 ====================

    /**
     * 护工任务列表 - 按老人分组，显示每个老人的任务进度
     */
    @GetMapping("/caregiver-task/elderly-list")
    public BaseResponse<List<Map<String, Object>>> caregiverTaskElderlyList(
            @RequestParam(required = false) String caregiverName) {
        try {
            // 获取该护工负责的老人及其任务进度
            String sql =
                "SELECT e.elderly_id AS elderlyId, " +
                "e.elderly_name AS elderlyName, " +
                "e.profile_photo AS avatarUrl, " +
                "e.caregiver_name AS caregiverName, " +
                "(SELECT level_name FROM sys_care_level WHERE level_id = e.care_level_id) AS careLevelName, " +
                "(SELECT CONCAT('501-', LPAD(e.bed_id, 2, '0'))) AS bedNo, " +
                "COUNT(ct.task_id) AS totalTasks, " +
                "SUM(CASE WHEN ct.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completedTasks " +
                "FROM res_elderly e " +
                "LEFT JOIN caregiver_task ct ON ct.elderly_id = e.elderly_id " +
                "WHERE e.caregiver_name IS NOT NULL AND e.caregiver_name != '' ";
            if (caregiverName != null && !caregiverName.isEmpty()) {
                sql += " AND e.caregiver_name = '" + caregiverName.replace("'", "") + "' ";
            }
            sql += "GROUP BY e.elderly_id ORDER BY e.elderly_name";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 某个老人的任务明细列表
     */
    @GetMapping("/caregiver-task/task-list")
    public BaseResponse<List<Map<String, Object>>> caregiverTaskList(
            @RequestParam Long elderlyId) {
        try {
            String sql =
                "SELECT ct.task_id AS taskId, ct.task_name AS taskName, " +
                "ct.task_type AS taskType, ct.status, ct.priority, " +
                "ct.scheduled_date AS scheduledDate, ct.start_time AS startTime, " +
                "ct.end_time AS endTime, ct.assignee_name AS assigneeName, " +
                "ct.creator_name AS creatorName, ct.description, " +
                "ct.completed_at AS completedAt, ct.reward_points AS rewardPoints, " +
                "ct.created_at AS createdAt, " +
                "e.elderly_name AS elderlyName " +
                "FROM caregiver_task ct " +
                "LEFT JOIN res_elderly e ON e.elderly_id = ct.elderly_id " +
                "WHERE ct.elderly_id = ? " +
                "ORDER BY ct.scheduled_date DESC, ct.start_time ASC";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql, elderlyId);
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 任务详情（含待办事项和日志）
     */
    @GetMapping("/caregiver-task/detail")
    public BaseResponse<Map<String, Object>> caregiverTaskDetail(
            @RequestParam Integer taskId) {
        try {
            // 任务基本信息
            Map<String, Object> task = jdbcTemplate.queryForMap(
                "SELECT ct.task_id AS taskId, ct.elderly_id AS elderlyId, " +
                "ct.task_name AS taskName, ct.task_type AS taskType, " +
                "ct.assignee_id AS assigneeId, ct.assignee_name AS assigneeName, " +
                "ct.creator_id AS creatorId, ct.creator_name AS creatorName, " +
                "ct.status, ct.priority, " +
                "ct.scheduled_date AS scheduledDate, ct.start_time AS startTime, " +
                "ct.end_time AS endTime, ct.description, " +
                "ct.completed_at AS completedAt, ct.complete_remark AS completeRemark, " +
                "ct.reward_points AS rewardPoints, " +
                "ct.created_at AS createdAt, ct.updated_at AS updatedAt, " +
                "e.elderly_name AS elderlyName " +
                "FROM caregiver_task ct " +
                "LEFT JOIN res_elderly e ON e.elderly_id = ct.elderly_id " +
                "WHERE ct.task_id = ?", taskId);

            // 待办事项
            List<Map<String, Object>> items = jdbcTemplate.queryForList(
                "SELECT item_id AS itemId, item_name AS itemName, item_order AS itemOrder, " +
                "is_completed AS isCompleted, completed_at AS completedAt " +
                "FROM caregiver_task_item WHERE task_id = ? ORDER BY itemOrder", taskId);

            // 任务日志
            List<Map<String, Object>> logs = jdbcTemplate.queryForList(
                "SELECT log_id AS logId, action_type AS actionType, content, " +
                "operator_name AS operatorName, created_at AS createdAt " +
                "FROM caregiver_task_log WHERE task_id = ? ORDER BY created_at DESC", taskId);

            Map<String, Object> result = new HashMap<>();
            result.put("task", task);
            result.put("items", items);
            result.put("logs", logs);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 确认完成任务（含积分奖励）
     */
    @PostMapping("/caregiver-task/complete")
    public BaseResponse<Map<String, Object>> caregiverTaskComplete(
            @RequestParam Integer taskId) {
        try {
            // 更新任务状态
            jdbcTemplate.update(
                "UPDATE caregiver_task SET status='COMPLETED', completed_at=NOW(), updated_at=NOW() WHERE task_id=?",
                taskId);

            // 获取任务积分
            int points = jdbcTemplate.queryForObject(
                "SELECT COALESCE(reward_points, 100) FROM caregiver_task WHERE task_id=?", Integer.class, taskId);

            // 标记所有子项为完成
            jdbcTemplate.update(
                "UPDATE caregiver_task_item SET is_completed=1, completed_at=NOW() WHERE task_id=? AND is_completed=0",
                taskId);

            // 写日志
            jdbcTemplate.update(
                "INSERT INTO caregiver_task_log (task_id, action_type, content, operator_name, created_at) VALUES (?, 'COMPLETE', CONCAT('任务已完成，获得', ?, '积分奖励'), '护工', NOW())",
                taskId, points);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("rewardPoints", points);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    /**
     * 护工今日任务奖励统计（本日收入）
     * 统计今天该护工完成任务的积分总和，并按积分汇率折算为金额
     */
    @GetMapping("/caregiver-task/today-reward")
    public BaseResponse<Map<String, Object>> caregiverTaskTodayReward(
            @RequestParam(required = false) String caregiverName) {
        try {
            // 统计今天该护工完成任务的积分总和（通过老人归属护工关联）
            int points = 0;
            if (caregiverName != null && !caregiverName.isEmpty()) {
                String sql = "SELECT COALESCE(SUM(ct.reward_points), 0) AS total " +
                        "FROM caregiver_task ct " +
                        "JOIN res_elderly e ON ct.elderly_id = e.elderly_id " +
                        "WHERE e.caregiver_name = ? " +
                        "AND ct.status = 'COMPLETED' " +
                        "AND DATE(ct.completed_at) = CURDATE()";
                points = jdbcTemplate.queryForObject(sql, Integer.class, caregiverName);
            }
            // 查询积分汇率（1 积分 = 多少元）
            double rate = 0.1; // 默认 1 积分 = 0.1 元
            try {
                Map<String, Object> rateRow = jdbcTemplate.queryForMap(
                        "SELECT points_to_rmb FROM res_points_rate_config WHERE id = 1");
                if (rateRow.get("points_to_rmb") != null) {
                    rate = ((Number) rateRow.get("points_to_rmb")).doubleValue();
                }
            } catch (Exception ex) { /* 用默认汇率 */ }
            if (rate <= 0) rate = 0.1;
            double amount = points * rate;
            Map<String, Object> result = new HashMap<>();
            result.put("points", points);
            result.put("amount", String.format("%.2f", amount));
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 护工已完成任务明细列表（按护工姓名+月份筛选）
     */
    @GetMapping("/caregiver-task/completed-list")
    public BaseResponse<List<Map<String, Object>>> caregiverTaskCompletedList(
            @RequestParam(required = false) String caregiverName,
            @RequestParam(required = false) String month) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT ct.task_id, ct.elderly_id, e.elderly_name, " +
                "ct.task_name, ct.task_type, ct.reward_points, " +
                "ct.completed_at, ct.complete_remark, ct.priority " +
                "FROM caregiver_task ct " +
                "JOIN res_elderly e ON ct.elderly_id = e.elderly_id " +
                "WHERE ct.status = 'COMPLETED' ");
            List<Object> params = new java.util.ArrayList<>();
            if (caregiverName != null && !caregiverName.isEmpty()) {
                sql.append("AND e.caregiver_name = ? ");
                params.add(caregiverName);
            }
            if (month != null && !month.isEmpty() && month.length() >= 7) {
                sql.append("AND DATE_FORMAT(ct.completed_at, '%Y-%m') = ? ");
                params.add(month.substring(0, 7));
            }
            sql.append("ORDER BY ct.completed_at DESC LIMIT 100");
            List<Map<String, Object>> records = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            // 查积分汇率（1 积分 = 多少元）
            double rate = 0.1; // 默认 1 积分 = 0.1 元
            try {
                Map<String, Object> rateRow = jdbcTemplate.queryForMap(
                        "SELECT points_to_rmb FROM res_points_rate_config WHERE id = 1");
                if (rateRow.get("points_to_rmb") != null) {
                    rate = ((Number) rateRow.get("points_to_rmb")).doubleValue();
                }
            } catch (Exception ex) { /* 用默认汇率 */ }
            if (rate <= 0) rate = 0.1;
            // 格式化返回
            List<Map<String, Object>> result = new java.util.ArrayList<>();
            for (Map<String, Object> row : records) {
                Map<String, Object> item = new HashMap<>();
                int pts = ((Number) row.getOrDefault("reward_points", 0)).intValue();
                item.put("task_id", row.get("task_id"));
                item.put("taskName", row.get("task_name"));
                item.put("taskType", row.get("task_type"));
                item.put("elderlyName", row.get("elderly_name"));
                item.put("points", pts);
                item.put("amount", String.format("%.2f", pts * rate));
                Object completedAt = row.get("completed_at");
                item.put("time", completedAt != null ? completedAt.toString() : "");
                item.put("remark", row.get("complete_remark"));
                item.put("priority", row.get("priority"));
                result.add(item);
            }
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 交接确认（检查未完成任务数）
     */
    @PostMapping("/caregiver-task/handover-check")
    public BaseResponse<Map<String, Object>> caregiverTaskHandoverCheck(
            @RequestParam Long elderlyId) {
        try {
            int incompleteCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM caregiver_task WHERE elderly_id=? AND status IN ('IN_PROGRESS','OVERDUE')",
                Integer.class, elderlyId);

            Map<String, Object> result = new HashMap<>();
            result.put("elderlyId", elderlyId);
            result.put("incompleteTasks", incompleteCount);
            result.put("canHandover", incompleteCount == 0);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ==================== 部门管理 ====================
    @GetMapping("/department/tree")
    public BaseResponse<List<Map<String, Object>>> departmentTree() {
        try {
            String sql = "SELECT id AS id, dept_name AS label, parent_id AS parentId, sort_order AS sortOrder FROM res_department ORDER BY parent_id, sort_order";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
            return BaseResponse.success(buildTree(list, 0));
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/department")
    public BaseResponse<Boolean> saveDepartment(@RequestBody Map<String, Object> body) {
        try {
            Integer id = toInt(body.get("id"));
            String name = toStr(body.get("deptName"));
            Integer parentId = toInt(body.get("parentId"));
            if (parentId == null) parentId = 0;
            if (id != null) {
                jdbcTemplate.update("UPDATE res_department SET dept_name=?, parent_id=?, updated_at=NOW() WHERE id=?", name, parentId, id);
            } else {
                jdbcTemplate.update("INSERT INTO res_department (dept_name, parent_id) VALUES (?,?)", name, parentId);
            }
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/department/{id}")
    public BaseResponse<Boolean> deleteDepartment(@PathVariable Integer id) {
        try {
            Long childCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM res_department WHERE parent_id=?", Long.class, id);
            if (childCount != null && childCount > 0) {
                return BaseResponse.error(400, "该部门下有子部门，无法删除");
            }
            jdbcTemplate.update("DELETE FROM res_department WHERE id=?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 岗位管理 ====================
    @GetMapping("/position/list")
    public BaseResponse<List<Map<String, Object>>> positionList() {
        try {
            String sql = "SELECT id, post_name AS postName, permissions, account_count AS accountCount, creator, DATE_FORMAT(created_at,'%Y-%m-%d %H:%i:%s') AS createdAt FROM res_position ORDER BY id";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/position/{id}")
    public BaseResponse<Map<String, Object>> positionDetail(@PathVariable Integer id) {
        try {
            String sql = "SELECT id, post_name AS postName, permissions, creator, DATE_FORMAT(created_at,'%Y-%m-%d %H:%i:%s') AS createdAt FROM res_position WHERE id=?";
            Map<String, Object> data = jdbcTemplate.queryForMap(sql, id);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/position")
    public BaseResponse<Boolean> savePosition(@RequestBody Map<String, Object> body) {
        try {
            Integer id = toInt(body.get("id"));
            String postName = toStr(body.get("postName"));
            String permissions = toStr(body.get("permissions"));
            if (id != null) {
                jdbcTemplate.update("UPDATE res_position SET post_name=?, permissions=?, updated_at=NOW() WHERE id=?", postName, permissions, id);
            } else {
                String creator = toStr(body.get("creator"));
                if (creator == null || creator.isEmpty()) creator = "管理员";
                jdbcTemplate.update("INSERT INTO res_position (post_name, permissions, creator) VALUES (?,?,?)", postName, permissions, creator);
            }
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/position/{id}")
    public BaseResponse<Boolean> deletePosition(@PathVariable Integer id) {
        try {
            Long empCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM res_employee WHERE position_id=?", Long.class, id);
            if (empCount != null && empCount > 0) {
                return BaseResponse.error(400, "该岗位关联了员工，无法删除");
            }
            jdbcTemplate.update("DELETE FROM res_position WHERE id=?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    // ==================== 员工管理 ====================
    @GetMapping("/employee/list")
    public BaseResponse<Map<String, Object>> employeeList(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String idCard,
            @RequestParam(required = false) Integer deptId,
            @RequestParam(required = false) Integer positionId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            StringBuilder where = new StringBuilder(" WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (name != null && !name.isEmpty()) { where.append(" AND e.name LIKE ?"); params.add("%" + name + "%"); }
            if (phone != null && !phone.isEmpty()) { where.append(" AND e.phone LIKE ?"); params.add("%" + phone + "%"); }
            if (idCard != null && !idCard.isEmpty()) { where.append(" AND e.id_card LIKE ?"); params.add("%" + idCard + "%"); }
            if (deptId != null) { where.append(" AND e.dept_id=?"); params.add(deptId); }
            if (positionId != null) { where.append(" AND e.position_id=?"); params.add(positionId); }
            if (status != null && !status.isEmpty()) { where.append(" AND e.status=?"); params.add(status); }

            String countSql = "SELECT COUNT(*) FROM res_employee e" + where;
            int total = jdbcTemplate.queryForObject(countSql, Integer.class, params.toArray());

            String dataSql = "SELECT e.id, e.name, e.avatar, e.phone, e.id_card AS idCard, e.dept_id AS deptId, e.dept_name AS deptName, "
                    + "e.position_id AS positionId, e.position_name AS positionName, e.account, e.password, e.is_caregiver AS isCaregiver, "
                    + "e.status, e.creator, DATE_FORMAT(e.created_at,'%Y-%m-%d %H:%i:%s') AS createdAt "
                    + "FROM res_employee e" + where + " ORDER BY e.id LIMIT " + ((pageNum-1)*pageSize) + "," + pageSize;
            List<Map<String, Object>> list = jdbcTemplate.queryForList(dataSql, params.toArray());

            Map<String, Object> result = new HashMap<>();
            result.put("records", list);
            result.put("total", total);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/employee")
    public BaseResponse<Boolean> saveEmployee(@RequestBody Map<String, Object> body) {
        try {
            Integer id = toInt(body.get("id"));
            if (id != null) {
                jdbcTemplate.update("UPDATE res_employee SET name=?, avatar=?, phone=?, id_card=?, dept_id=?, dept_name=?, position_id=?, position_name=?, account=?, password=?, is_caregiver=?, status=?, updated_at=NOW() WHERE id=?",
                    toStr(body.get("name")), toStr(body.get("avatar")), toStr(body.get("phone")), toStr(body.get("idCard")),
                    toInt(body.get("deptId")), toStr(body.get("deptName")), toInt(body.get("positionId")), toStr(body.get("positionName")),
                    toStr(body.get("account")), toStr(body.get("password")), toInt(body.get("isCaregiver")), toStr(body.get("status")), id);
            } else {
                String creator = toStr(body.get("creator"));
                if (creator == null || creator.isEmpty()) creator = "管理员";
                String empStatus = toStr(body.get("status"));
                if (empStatus == null || empStatus.isEmpty()) empStatus = "ACTIVE";
                jdbcTemplate.update("INSERT INTO res_employee (name, avatar, phone, id_card, dept_id, dept_name, position_id, position_name, account, password, is_caregiver, status, creator) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    toStr(body.get("name")), toStr(body.get("avatar")), toStr(body.get("phone")), toStr(body.get("idCard")),
                    toInt(body.get("deptId")), toStr(body.get("deptName")), toInt(body.get("positionId")), toStr(body.get("positionName")),
                    toStr(body.get("account")), toStr(body.get("password")), toInt(body.get("isCaregiver")),
                    empStatus, creator);
            }
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    @PutMapping("/employee/toggle-status")
    public BaseResponse<Boolean> toggleEmployeeStatus(@RequestBody Map<String, Object> body) {
        try {
            Integer id = toInt(body.get("id"));
            Map<String, Object> row = jdbcTemplate.queryForMap("SELECT status FROM res_employee WHERE id=?", id);
            String current = (String) row.get("status");
            String next = "ACTIVE".equals(current) ? "DISABLED" : "ACTIVE";
            jdbcTemplate.update("UPDATE res_employee SET status=?, updated_at=NOW() WHERE id=?", next, id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "操作失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/employee/{id}")
    public BaseResponse<Boolean> deleteEmployee(@PathVariable Integer id) {
        try {
            jdbcTemplate.update("DELETE FROM res_employee WHERE id=?", id);
            return BaseResponse.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    @GetMapping("/employee/options")
    public BaseResponse<Map<String, Object>> employeeOptions() {
        try {
            List<Map<String, Object>> depts = jdbcTemplate.queryForList("SELECT id AS value, dept_name AS label FROM res_department WHERE parent_id!=0 ORDER BY sort_order");
            List<Map<String, Object>> positions = jdbcTemplate.queryForList("SELECT id AS value, post_name AS label FROM res_position ORDER BY id");
            Map<String, Object> result = new HashMap<>();
            result.put("departments", depts);
            result.put("positions", positions);
            return BaseResponse.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    private List<Map<String, Object>> buildTree(List<Map<String, Object>> list, int parentId) {
        List<Map<String, Object>> tree = new ArrayList<>();
        for (Map<String, Object> node : list) {
            if (((Number)node.get("parentId")).intValue() == parentId) {
                Map<String, Object> item = new HashMap<>(node);
                item.put("children", buildTree(list, ((Number)node.get("id")).intValue()));
                tree.add(item);
            }
        }
        return tree;
    }

    // ==================== 医生查房 ====================

    /**
     * 查房记录列表
     */
    @GetMapping("/ward-round/record-list")
    public BaseResponse<List<Map<String, Object>>> wardRoundRecordList() {
        try {
            String sql =
                "SELECT r.id, r.elderly_id AS elderlyId, e.elderly_name AS elderlyName, " +
                "r.record_time AS recordTime, r.operator_name AS operatorName, " +
                "r.basic_info AS basicInfo, r.vital_signs AS vitalSigns, r.doctor_advice AS doctorAdvice " +
                "FROM nrs_ward_round_record r " +
                "LEFT JOIN res_elderly e ON e.elderly_id = r.elderly_id " +
                "ORDER BY r.record_time DESC";
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql);
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询查房记录失败: " + e.getMessage());
        }
    }

    /**
     * 新增/更新单条查房记录
     */
    @PostMapping("/ward-round/update")
    public BaseResponse<String> wardRoundUpdate(@RequestBody Map<String, Object> body) {
        try {
            Long elderlyId = Long.valueOf(body.get("elderlyId").toString());
            String operatorName = body.get("operatorName") != null ? body.get("operatorName").toString() : "";
            String basicInfo = body.get("basicInfo") != null ? body.get("basicInfo").toString() : "{}";
            String vitalSigns = body.get("vitalSigns") != null ? body.get("vitalSigns").toString() : "{}";
            String doctorAdvice = body.get("doctorAdvice") != null ? body.get("doctorAdvice").toString() : "";

            // 检查今天是否已有该老人的查房记录
            String checkSql = "SELECT COUNT(*) FROM nrs_ward_round_record WHERE elderly_id=? AND DATE(record_time)=CURDATE()";
            Integer cnt = jdbcTemplate.queryForObject(checkSql, Integer.class, elderlyId);

            if (cnt != null && cnt > 0) {
                // 更新
                String updateSql = "UPDATE nrs_ward_round_record SET basic_info=?, vital_signs=?, doctor_advice=?, operator_name=?, record_time=NOW() WHERE elderly_id=? AND DATE(record_time)=CURDATE()";
                jdbcTemplate.update(updateSql, basicInfo, vitalSigns, doctorAdvice, operatorName, elderlyId);
            } else {
                // 插入
                String insertSql = "INSERT INTO nrs_ward_round_record (elderly_id, org_id, record_time, operator_name, basic_info, vital_signs, doctor_advice) VALUES (?, 1, NOW(), ?, ?, ?, ?)";
                jdbcTemplate.update(insertSql, elderlyId, operatorName, basicInfo, vitalSigns, doctorAdvice);
            }
            return BaseResponse.success("保存成功");
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "保存失败: " + e.getMessage());
        }
    }

    /**
     * 批量提交查房结果（新增登记页用）
     */
    @PostMapping("/ward-round/submit")
    public BaseResponse<String> wardRoundSubmit(@RequestBody Map<String, Object> body) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> records = (List<Map<String, Object>>) body.get("records");
            if (records == null || records.isEmpty()) {
                return BaseResponse.error(500, "无提交数据");
            }

            int successCount = 0;
            for (Map<String, Object> record : records) {
                Long elderlyId = Long.valueOf(record.get("elderlyId").toString());
                String operatorName = record.get("operatorName") != null ? record.get("operatorName").toString() : "";
                String basicInfo = record.get("basicInfo") != null ? record.get("basicInfo").toString() : "{}";
                String vitalSigns = record.get("vitalSigns") != null ? record.get("vitalSigns").toString() : "{}";
                String doctorAdvice = record.get("doctorAdvice") != null ? record.get("doctorAdvice").toString() : "";

                String checkSql = "SELECT COUNT(*) FROM nrs_ward_round_record WHERE elderly_id=? AND DATE(record_time)=CURDATE()";
                Integer cnt = jdbcTemplate.queryForObject(checkSql, Integer.class, elderlyId);

                if (cnt != null && cnt > 0) {
                    String updateSql = "UPDATE nrs_ward_round_record SET basic_info=?, vital_signs=?, doctor_advice=?, operator_name=?, record_time=NOW() WHERE elderly_id=? AND DATE(record_time)=CURDATE()";
                    jdbcTemplate.update(updateSql, basicInfo, vitalSigns, doctorAdvice, operatorName, elderlyId);
                } else {
                    String insertSql = "INSERT INTO nrs_ward_round_record (elderly_id, org_id, record_time, operator_name, basic_info, vital_signs, doctor_advice) VALUES (?, 1, NOW(), ?, ?, ?, ?)";
                    jdbcTemplate.update(insertSql, elderlyId, operatorName, basicInfo, vitalSigns, doctorAdvice);
                }
                successCount++;
            }
            return BaseResponse.success("成功提交" + successCount + "条查房记录");
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "批量提交失败: " + e.getMessage());
        }
    }

    /**
     * 查房详情
     */
    @GetMapping("/ward-round/detail")
    public BaseResponse<Map<String, Object>> wardRoundDetail(@RequestParam(required = false) Long id) {
        try {
            if (id == null) {
                return BaseResponse.error(500, "缺少id参数");
            }
            String sql =
                "SELECT r.id, r.elderly_id AS elderlyId, e.elderly_name AS elderlyName, " +
                "fb.floor_no AS floorNo, fb.bed_no AS bedNo, e.profile_photo AS avatarUrl, " +
                "r.record_time AS recordTime, r.operator_name AS operatorName, " +
                "r.basic_info AS basicInfo, r.vital_signs AS vitalSigns, r.doctor_advice AS doctorAdvice " +
                "FROM nrs_ward_round_record r " +
                "LEFT JOIN res_elderly e ON e.elderly_id = r.elderly_id " +
                "LEFT JOIN fac_bed fb ON fb.bed_id = e.bed_id " +
                "WHERE r.id=?";
            Map<String, Object> data = jdbcTemplate.queryForMap(sql, id);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    // ==================== 工作台 - 夜巡管理 ====================

    /**
     * 夜巡记录列表（可按状态/地点/日期筛选）
     */
    @GetMapping("/workspace/night-patrol/list")
    public BaseResponse<?> nightPatrolList(
            @RequestParam(required = false, defaultValue = "2") Integer orgId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String date) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT id, patrol_location AS patrolLocation, patrol_time AS patrolTime, " +
                "reporter_id AS reporterId, reporter_name AS reporterName, status, remark, images, org_id AS orgId " +
                "FROM night_patrol WHERE org_id = ?");
            List<Object> args = new ArrayList<>();
            args.add(orgId);
            if (status != null && !status.isEmpty()) {
                sql.append(" AND status = ?");
                args.add(status);
            }
            if (location != null && !location.isEmpty()) {
                sql.append(" AND patrol_location = ?");
                args.add(location);
            }
            if (date != null && !date.isEmpty()) {
                sql.append(" AND DATE(patrol_time) = ?");
                args.add(date);
            }
            sql.append(" ORDER BY patrol_time DESC");
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), args.toArray());
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 夜巡记录详情
     */
    @GetMapping("/workspace/night-patrol/detail")
    public BaseResponse<?> nightPatrolDetail(@RequestParam Long id) {
        try {
            String sql = "SELECT id, patrol_location AS patrolLocation, patrol_time AS patrolTime, " +
                "reporter_id AS reporterId, reporter_name AS reporterName, status, remark, images, org_id AS orgId " +
                "FROM night_patrol WHERE id = ?";
            Map<String, Object> data = jdbcTemplate.queryForMap(sql, id);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 新增夜巡记录
     */
    @PostMapping("/workspace/night-patrol/create")
    public BaseResponse<?> nightPatrolCreate(@RequestBody Map<String, Object> body) {
        try {
            String location = body.get("patrolLocation") != null ? body.get("patrolLocation").toString() : "";
            String status = body.get("status") != null ? body.get("status").toString() : "NORMAL";
            String remark = body.get("remark") != null ? body.get("remark").toString() : "";
            String images = body.get("images") != null ? body.get("images").toString() : "[]";
            Integer reporterId = body.get("reporterId") != null ? Integer.valueOf(body.get("reporterId").toString()) : 0;
            String reporterName = body.get("reporterName") != null ? body.get("reporterName").toString() : "";
            Integer orgId = body.get("orgId") != null ? Integer.valueOf(body.get("orgId").toString()) : 2;
            String insertSql = "INSERT INTO night_patrol(patrol_location, patrol_time, reporter_id, reporter_name, status, remark, images, org_id) VALUES(?, NOW(), ?, ?, ?, ?, ?, ?)";
            jdbcTemplate.update(insertSql, location, reporterId, reporterName, status, remark, images, orgId);
            return BaseResponse.success("上报成功");
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "上报失败: " + e.getMessage());
        }
    }

    // ==================== 工作台 - 错衣/缺衣登记 ====================

    @GetMapping("/workspace/laundry-reg/list")
    public BaseResponse<?> laundryRegList(
            @RequestParam(required = false, defaultValue = "2") Integer orgId,
            @RequestParam(required = false) String type) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT id, title, type, description, images, reporter_id AS reporterId, " +
                "reporter_name AS reporterName, org_id AS orgId, created_at AS createdAt " +
                "FROM laundry_registration WHERE org_id = ?");
            List<Object> args = new ArrayList<>();
            args.add(orgId);
            if (type != null && !type.isEmpty()) {
                sql.append(" AND type = ?");
                args.add(type);
            }
            sql.append(" ORDER BY created_at DESC");
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), args.toArray());
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/workspace/laundry-reg/create")
    public BaseResponse<?> laundryRegCreate(@RequestBody Map<String, Object> body) {
        try {
            String title = body.get("title") != null ? body.get("title").toString() : "";
            String type = body.get("type") != null ? body.get("type").toString() : "WRONG_CLOTH";
            String description = body.get("description") != null ? body.get("description").toString() : "";
            String images = body.get("images") != null ? body.get("images").toString() : "[]";
            Integer reporterId = body.get("reporterId") != null ? Integer.valueOf(body.get("reporterId").toString()) : 0;
            String reporterName = body.get("reporterName") != null ? body.get("reporterName").toString() : "";
            Integer orgId = body.get("orgId") != null ? Integer.valueOf(body.get("orgId").toString()) : 2;
            String insertSql = "INSERT INTO laundry_registration(title, type, description, images, reporter_id, reporter_name, org_id) VALUES(?, ?, ?, ?, ?, ?, ?)";
            jdbcTemplate.update(insertSql, title, type, description, images, reporterId, reporterName, orgId);
            return BaseResponse.success("登记成功");
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "登记失败: " + e.getMessage());
        }
    }

    // ==================== 工作台 - 任务交接 ====================

    @GetMapping("/workspace/handover/list")
    public BaseResponse<?> handoverList(
            @RequestParam(required = false, defaultValue = "2") Integer orgId,
            @RequestParam(required = false) String status) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT id, elderly_id AS elderlyId, elderly_name AS elderlyName, bed_no AS bedNo, " +
                "care_level AS careLevel, submitter_id AS submitterId, submitter_name AS submitterName, " +
                "receiver_id AS receiverId, receiver_name AS receiverName, receive_time AS receiveTime, " +
                "status, total_tasks AS totalTasks, completed_tasks AS completedTasks, org_id AS orgId, created_at AS createdAt " +
                "FROM task_handover WHERE org_id = ?");
            List<Object> args = new ArrayList<>();
            args.add(orgId);
            if (status != null && !status.isEmpty()) {
                sql.append(" AND status = ?");
                args.add(status);
            }
            sql.append(" ORDER BY created_at DESC");
            List<Map<String, Object>> list = jdbcTemplate.queryForList(sql.toString(), args.toArray());
            return BaseResponse.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/workspace/handover/detail")
    public BaseResponse<?> handoverDetail(@RequestParam Long id) {
        try {
            String sql = "SELECT id, elderly_id AS elderlyId, elderly_name AS elderlyName, bed_no AS bedNo, " +
                "care_level AS careLevel, submitter_id AS submitterId, submitter_name AS submitterName, " +
                "receiver_id AS receiverId, receiver_name AS receiverName, receive_time AS receiveTime, " +
                "status, total_tasks AS totalTasks, completed_tasks AS completedTasks, task_detail AS taskDetail, org_id AS orgId, created_at AS createdAt " +
                "FROM task_handover WHERE id = ?";
            Map<String, Object> data = jdbcTemplate.queryForMap(sql, id);
            return BaseResponse.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/workspace/handover/receive")
    public BaseResponse<?> handoverReceive(@RequestBody Map<String, Object> body) {
        try {
            Long id = Long.valueOf(body.get("id").toString());
            Integer receiverId = body.get("receiverId") != null ? Integer.valueOf(body.get("receiverId").toString()) : 0;
            String receiverName = body.get("receiverName") != null ? body.get("receiverName").toString() : "";
            String updateSql = "UPDATE task_handover SET status='RECEIVED', receiver_id=?, receiver_name=?, receive_time=NOW() WHERE id=? AND status='PENDING'";
            int n = jdbcTemplate.update(updateSql, receiverId, receiverName, id);
            if (n > 0) return BaseResponse.success("接收成功");
            return BaseResponse.error(500, "该交接已被接收或不存在");
        } catch (Exception e) {
            e.printStackTrace();
            return BaseResponse.error(500, "接收失败: " + e.getMessage());
        }
    }
}
