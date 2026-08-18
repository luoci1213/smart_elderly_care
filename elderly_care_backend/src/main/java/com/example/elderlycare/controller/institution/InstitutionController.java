package com.example.elderlycare.controller.institution;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.elderlycare.dto.request.*;
import com.example.elderlycare.dto.response.BaseResponse;
import com.example.elderlycare.dto.response.DashboardVO;
import com.example.elderlycare.dto.response.ElderlyHealthVO;
import com.example.elderlycare.dto.response.PageResponse;
import com.example.elderlycare.entity.*;
import com.example.elderlycare.service.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/institution")
public class InstitutionController {

    @Autowired
    private SysOrganizationService organizationService;
    @Autowired
    private SysUserService userService;
    @Autowired
    private SysMessageService messageService;
    @Autowired
    private ResElderlyService elderlyService;
    @Autowired
    private ResHealthRecordService healthRecordService;
    @Autowired
    private ResCheckInService checkInService;
    @Autowired
    private FacBedService bedService;
    @Autowired
    private FacCareLevelService careLevelService;
    @Autowired
    private NrsCareTaskService careTaskService;
    @Autowired
    private MedMedicationService medicationService;
    @Autowired
    private MedWardRoundService wardRoundService;
    @Autowired
    private NrsOutingService outingService;
    @Autowired
    private AppApprovalService approvalService;
    @Autowired
    private AppApprovalNodeService approvalNodeService;
    @Autowired
    private NrsNightPatrolService nightPatrolService;
    @Autowired
    private QlyEvaluationService evaluationService;

    /**
     * 工作台首页：今日待办、待审批、待处理告警、快捷入口
     */
    @GetMapping("/dashboard")
    public BaseResponse<DashboardVO> dashboard(@RequestParam(required = false) Long orgId) {
        DashboardVO vo = new DashboardVO();
        LocalDate today = LocalDate.now();

        LambdaQueryWrapper<AppApproval> approvalWrapper = new LambdaQueryWrapper<>();
        approvalWrapper.eq(AppApproval::getStatus, "PENDING");
        if (orgId != null) {
            approvalWrapper.eq(AppApproval::getOrgId, orgId);
        }
        vo.setPendingApprovalCount(approvalService.count(approvalWrapper));

        LambdaQueryWrapper<NrsCareTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.in(NrsCareTask::getTaskStatus, "PENDING", "PROCESSING");
        if (orgId != null) {
            // 通过老人过滤机构
            List<Long> elderlyIds = getOrgElderlyIds(orgId);
            if (!elderlyIds.isEmpty()) {
                taskWrapper.in(NrsCareTask::getElderlyId, elderlyIds);
            }
        }
        vo.setPendingTaskCount(careTaskService.count(taskWrapper));

        LambdaQueryWrapper<SysMessage> msgWrapper = new LambdaQueryWrapper<>();
        msgWrapper.eq(SysMessage::getIsRead, 0);
        if (orgId != null) {
            msgWrapper.eq(SysMessage::getReceiverId, orgId);
        }
        vo.setAbnormalCount(messageService.count(msgWrapper));

        LambdaQueryWrapper<ResCheckIn> checkInWrapper = new LambdaQueryWrapper<>();
        checkInWrapper.eq(ResCheckIn::getCheckInDate, today);
        if (orgId != null) {
            checkInWrapper.eq(ResCheckIn::getOrgId, orgId);
        }
        vo.setTodayCheckInCount(checkInService.count(checkInWrapper));

        LambdaQueryWrapper<ResElderly> elderlyWrapper = new LambdaQueryWrapper<>();
        if (orgId != null) {
            elderlyWrapper.eq(ResElderly::getOrgId, orgId);
        }
        vo.setTotalElderlyCount(elderlyService.count(elderlyWrapper));

        LambdaQueryWrapper<FacBed> bedWrapper = new LambdaQueryWrapper<>();
        if (orgId != null) {
            bedWrapper.eq(FacBed::getOrgId, orgId);
        }
        vo.setTotalBedCount(bedService.count(bedWrapper));
        bedWrapper.isNotNull(FacBed::getCurrentElderlyId);
        vo.setOccupiedBedCount(bedService.count(bedWrapper));

        LambdaQueryWrapper<SysMessage> recentWrapper = new LambdaQueryWrapper<>();
        recentWrapper.orderByDesc(SysMessage::getCreatedAt).last("LIMIT 5");
        vo.setRecentMessages(messageService.list(recentWrapper));

        return BaseResponse.success(vo);
    }

    /**
     * 老人查询：按姓名/房间/护理等级查询、查看健康档案
     */
    @GetMapping("/elderly")
    public BaseResponse<PageResponse<ResElderly>> queryElderly(
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String roomNo,
            @RequestParam(required = false) Long careLevelId,
            PageRequest pageRequest) {
        LambdaQueryWrapper<ResElderly> wrapper = new LambdaQueryWrapper<>();
        if (orgId != null) {
            wrapper.eq(ResElderly::getOrgId, orgId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(ResElderly::getElderlyName, keyword);
        }
        if (careLevelId != null) {
            wrapper.eq(ResElderly::getCareLevelId, careLevelId);
        }
        if (roomNo != null && !roomNo.isEmpty()) {
            List<Long> bedIds = bedService.list(new LambdaQueryWrapper<FacBed>().eq(FacBed::getRoomNo, roomNo))
                    .stream().map(FacBed::getBedId).collect(Collectors.toList());
            if (!bedIds.isEmpty()) {
                wrapper.in(ResElderly::getBedId, bedIds);
            }
        }
        wrapper.orderByDesc(ResElderly::getElderlyId);
        Page<ResElderly> page = elderlyService.page(new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize()), wrapper);
        PageResponse<ResElderly> response = new PageResponse<>();
        BeanUtils.copyProperties(page, response);
        response.setRecords(page.getRecords());
        return BaseResponse.success(response);
    }

    /**
     * 查看老人健康档案
     */
    @GetMapping("/elderly/{elderlyId}/health")
    public BaseResponse<ElderlyHealthVO> elderlyHealth(@PathVariable Long elderlyId) {
        ResElderly elderly = elderlyService.getById(elderlyId);
        if (elderly == null) {
            return BaseResponse.error("老人不存在");
        }
        ElderlyHealthVO vo = new ElderlyHealthVO();
        BeanUtils.copyProperties(elderly, vo);
        if (elderly.getCareLevelId() != null) {
            FacCareLevel level = careLevelService.getById(elderly.getCareLevelId());
            vo.setCareLevelName(level != null ? level.getLevelName() : null);
        }
        if (elderly.getBedId() != null) {
            FacBed bed = bedService.getById(elderly.getBedId());
            if (bed != null) {
                vo.setBedNo(bed.getBedNo());
                vo.setRoomNo(bed.getRoomNo());
            }
        }
        LambdaQueryWrapper<ResHealthRecord> vitalWrapper = new LambdaQueryWrapper<>();
        vitalWrapper.eq(ResHealthRecord::getElderlyId, elderlyId).orderByDesc(ResHealthRecord::getRecordTime).last("LIMIT 20");
        vo.setVitalSigns(healthRecordService.list(vitalWrapper));

        LambdaQueryWrapper<MedMedication> medWrapper = new LambdaQueryWrapper<>();
        medWrapper.eq(MedMedication::getElderlyId, elderlyId).eq(MedMedication::getStatus, "ACTIVE").orderByDesc(MedMedication::getMedicationId);
        vo.setMedications(medicationService.list(medWrapper));

        LambdaQueryWrapper<NrsCareTask> careWrapper = new LambdaQueryWrapper<>();
        careWrapper.eq(NrsCareTask::getElderlyId, elderlyId).orderByDesc(NrsCareTask::getCreatedAt).last("LIMIT 20");
        vo.setCareRecords(careTaskService.list(careWrapper));

        return BaseResponse.success(vo);
    }

    /**
     * 护理任务：查看今日护理任务、执行记录
     */
    @GetMapping("/care-tasks")
    public BaseResponse<PageResponse<NrsCareTask>> careTasks(
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) String taskStatus,
            @RequestParam(required = false) Long assigneeId,
            PageRequest pageRequest) {
        LambdaQueryWrapper<NrsCareTask> wrapper = new LambdaQueryWrapper<>();
        if (taskStatus != null && !taskStatus.isEmpty()) {
            wrapper.eq(NrsCareTask::getTaskStatus, taskStatus);
        }
        if (assigneeId != null) {
            wrapper.eq(NrsCareTask::getAssigneeId, assigneeId);
        }
        if (orgId != null) {
            List<Long> elderlyIds = getOrgElderlyIds(orgId);
            if (!elderlyIds.isEmpty()) {
                wrapper.in(NrsCareTask::getElderlyId, elderlyIds);
            }
        }
        wrapper.orderByDesc(NrsCareTask::getScheduledTime);
        Page<NrsCareTask> page = careTaskService.page(new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize()), wrapper);
        PageResponse<NrsCareTask> response = new PageResponse<>();
        BeanUtils.copyProperties(page, response);
        response.setRecords(page.getRecords());
        return BaseResponse.success(response);
    }

    /**
     * 更新护理任务状态
     */
    @PostMapping("/care-tasks/{taskId}/complete")
    public BaseResponse<Void> completeCareTask(@PathVariable Long taskId, @RequestBody(required = false) String remark) {
        NrsCareTask task = careTaskService.getById(taskId);
        if (task == null) {
            return BaseResponse.error("任务不存在");
        }
        LambdaUpdateWrapper<NrsCareTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(NrsCareTask::getTaskId, taskId)
                .set(NrsCareTask::getTaskStatus, "COMPLETED")
                .set(NrsCareTask::getCompletedAt, LocalDateTime.now())
                .set(NrsCareTask::getCompleteRemark, remark);
        careTaskService.update(wrapper);
        return BaseResponse.success();
    }

    /**
     * 用药任务：查看今日发药任务
     */
    @GetMapping("/medications")
    public BaseResponse<PageResponse<MedMedication>> medications(
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) String status,
            PageRequest pageRequest) {
        LambdaQueryWrapper<MedMedication> wrapper = new LambdaQueryWrapper<>();
        if (elderlyId != null) {
            wrapper.eq(MedMedication::getElderlyId, elderlyId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(MedMedication::getStatus, status);
        }
        if (orgId != null) {
            List<Long> elderlyIds = getOrgElderlyIds(orgId);
            if (!elderlyIds.isEmpty()) {
                wrapper.in(MedMedication::getElderlyId, elderlyIds);
            }
        }
        wrapper.orderByDesc(MedMedication::getMedicationId);
        Page<MedMedication> page = medicationService.page(new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize()), wrapper);
        PageResponse<MedMedication> response = new PageResponse<>();
        BeanUtils.copyProperties(page, response);
        response.setRecords(page.getRecords());
        return BaseResponse.success(response);
    }

    /**
     * 健康录入
     */
    @PostMapping("/vital-signs")
    public BaseResponse<Void> saveVitalSign(@RequestBody @Validated VitalSignRequest request) {
        ResHealthRecord record = new ResHealthRecord();
        BeanUtils.copyProperties(request, record);
        if (record.getRecordTime() == null) {
            record.setRecordTime(LocalDateTime.now());
        }
        if (record.getIsAbnormal() == null) {
            record.setIsAbnormal(0);
        }
        healthRecordService.save(record);
        return BaseResponse.success();
    }

    /**
     * 巡房签到：按楼层/房间巡房、签到并记录查房情况
     */
    @GetMapping("/ward-rounds")
    public BaseResponse<PageResponse<MedWardRound>> wardRounds(
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) Long elderlyId,
            @RequestParam(required = false) String roundDate,
            PageRequest pageRequest) {
        LambdaQueryWrapper<MedWardRound> wrapper = new LambdaQueryWrapper<>();
        if (elderlyId != null) {
            wrapper.eq(MedWardRound::getElderlyId, elderlyId);
        }
        if (roundDate != null && !roundDate.isEmpty()) {
            wrapper.eq(MedWardRound::getRoundDate, LocalDate.parse(roundDate));
        }
        if (orgId != null) {
            List<Long> elderlyIds = getOrgElderlyIds(orgId);
            if (!elderlyIds.isEmpty()) {
                wrapper.in(MedWardRound::getElderlyId, elderlyIds);
            }
        }
        wrapper.orderByDesc(MedWardRound::getRoundDate).orderByDesc(MedWardRound::getRoundTime);
        Page<MedWardRound> page = wardRoundService.page(new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize()), wrapper);
        PageResponse<MedWardRound> response = new PageResponse<>();
        BeanUtils.copyProperties(page, response);
        response.setRecords(page.getRecords());
        return BaseResponse.success(response);
    }

    @PostMapping("/ward-rounds")
    public BaseResponse<Void> saveWardRound(@RequestBody @Validated WardRoundRequest request) {
        MedWardRound round = new MedWardRound();
        BeanUtils.copyProperties(request, round);
        if (round.getRoundType() == null) {
            round.setRoundType("ROUTINE");
        }
        wardRoundService.save(round);
        return BaseResponse.success();
    }

    /**
     * 外出审批：审批老人外出申请
     */
    @GetMapping("/outing-approvals")
    public BaseResponse<PageResponse<NrsOuting>> outingApprovals(
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) String status,
            PageRequest pageRequest) {
        LambdaQueryWrapper<NrsOuting> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(NrsOuting::getStatus, status);
        }
        if (orgId != null) {
            List<Long> elderlyIds = getOrgElderlyIds(orgId);
            if (!elderlyIds.isEmpty()) {
                wrapper.in(NrsOuting::getElderlyId, elderlyIds);
            }
        }
        wrapper.orderByDesc(NrsOuting::getOutingDate);
        Page<NrsOuting> page = outingService.page(new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize()), wrapper);
        PageResponse<NrsOuting> response = new PageResponse<>();
        BeanUtils.copyProperties(page, response);
        response.setRecords(page.getRecords());
        return BaseResponse.success(response);
    }

    @PostMapping("/outing-approvals/{outingId}/approve")
    public BaseResponse<Void> approveOuting(@PathVariable Long outingId, @RequestBody ApprovalHandleRequest request) {
        NrsOuting outing = outingService.getById(outingId);
        if (outing == null) {
            return BaseResponse.error("外出申请不存在");
        }
        LambdaUpdateWrapper<NrsOuting> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(NrsOuting::getOutingId, outingId)
                .set(NrsOuting::getStatus, "APPROVED")
                .set(NrsOuting::getApprovedBy, request.getApproverId());
        outingService.update(wrapper);
        return BaseResponse.success();
    }

    /**
     * 异常处理：接收并处理异常告警
     */
    @GetMapping("/abnormal")
    public BaseResponse<PageResponse<AppApproval>> abnormalList(
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) String status,
            PageRequest pageRequest) {
        LambdaQueryWrapper<AppApproval> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AppApproval::getApprovalType, "ABNORMAL", "FALL", "EMOTION", "HEALTH_ALERT");
        if (status != null && !status.isEmpty()) {
            wrapper.eq(AppApproval::getStatus, status);
        }
        if (orgId != null) {
            wrapper.eq(AppApproval::getOrgId, orgId);
        }
        wrapper.orderByDesc(AppApproval::getCreatedAt);
        Page<AppApproval> page = approvalService.page(new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize()), wrapper);
        PageResponse<AppApproval> response = new PageResponse<>();
        BeanUtils.copyProperties(page, response);
        response.setRecords(page.getRecords());
        return BaseResponse.success(response);
    }

    @PostMapping("/abnormal/{approvalId}/handle")
    public BaseResponse<Void> handleAbnormal(@PathVariable Long approvalId, @RequestBody ApprovalHandleRequest request) {
        AppApproval approval = approvalService.getById(approvalId);
        if (approval == null) {
            return BaseResponse.error("异常记录不存在");
        }
        LambdaUpdateWrapper<AppApproval> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AppApproval::getApprovalId, approvalId)
                .set(AppApproval::getStatus, request.getStatus() != null ? request.getStatus() : "HANDLED")
                .set(AppApproval::getFinalOpinion, request.getOpinion())
                .set(AppApproval::getUpdatedAt, LocalDateTime.now());
        approvalService.update(wrapper);
        return BaseResponse.success();
    }

    /**
     * 消息通知
     */
    @GetMapping("/messages")
    public BaseResponse<PageResponse<SysMessage>> messages(
            @RequestParam(required = false) Long receiverId,
            @RequestParam(required = false) Integer isRead,
            PageRequest pageRequest) {
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        if (receiverId != null) {
            wrapper.eq(SysMessage::getReceiverId, receiverId);
        }
        if (isRead != null) {
            wrapper.eq(SysMessage::getIsRead, isRead);
        }
        wrapper.orderByDesc(SysMessage::getCreatedAt);
        Page<SysMessage> page = messageService.page(new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize()), wrapper);
        PageResponse<SysMessage> response = new PageResponse<>();
        BeanUtils.copyProperties(page, response);
        response.setRecords(page.getRecords());
        return BaseResponse.success(response);
    }

    @PostMapping("/messages/{msgId}/read")
    public BaseResponse<Void> readMessage(@PathVariable Long msgId) {
        LambdaUpdateWrapper<SysMessage> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysMessage::getMsgId, msgId)
                .set(SysMessage::getIsRead, 1)
                .set(SysMessage::getReadAt, LocalDateTime.now());
        messageService.update(wrapper);
        return BaseResponse.success();
    }

    private List<Long> getOrgElderlyIds(Long orgId) {
        LambdaQueryWrapper<ResElderly> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResElderly::getOrgId, orgId);
        wrapper.select(ResElderly::getElderlyId);
        return elderlyService.list(wrapper).stream().map(ResElderly::getElderlyId).collect(Collectors.toList());
    }
}
