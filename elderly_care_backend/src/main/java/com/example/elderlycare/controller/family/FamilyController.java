package com.example.elderlycare.controller.family;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.elderlycare.dto.request.*;
import com.example.elderlycare.dto.response.BaseResponse;
import com.example.elderlycare.dto.response.DailySummaryVO;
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
@RequestMapping("/family")
public class FamilyController {

    @Autowired
    private ResElderlyService elderlyService;
    @Autowired
    private ResFamilyContactService familyContactService;
    @Autowired
    private ResHealthRecordService healthRecordService;
    @Autowired
    private FacBedService bedService;
    @Autowired
    private FacCareLevelService careLevelService;
    @Autowired
    private NrsCareTaskService careTaskService;
    @Autowired
    private MedWardRoundService wardRoundService;
    @Autowired
    private FinTransactionService transactionService;
    @Autowired
    private SysMessageService messageService;
    @Autowired
    private QlyEvaluationService evaluationService;
    @Autowired
    private DtyMealRecordService mealRecordService;
    @Autowired
    private NrsNightPatrolService nightPatrolService;
    @Autowired
    private SysOrganizationService organizationService;
    @Autowired
    private SysUserService userService;

    /**
     * 老人绑定：通过老人姓名/身份证/机构码绑定家中老人
     */
    @PostMapping("/bind")
    public BaseResponse<Void> bindElderly(@RequestBody @Validated BindElderlyRequest request) {
        LambdaQueryWrapper<ResElderly> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResElderly::getElderlyName, request.getElderlyName());
        if (request.getIdCard() != null && !request.getIdCard().isEmpty()) {
            wrapper.eq(ResElderly::getIdCard, request.getIdCard());
        }
        if (request.getOrgId() != null) {
            wrapper.eq(ResElderly::getOrgId, request.getOrgId());
        }
        ResElderly elderly = elderlyService.getOne(wrapper);
        if (elderly == null) {
            return BaseResponse.error("未找到匹配的老人，请核对姓名、身份证和机构");
        }
        ResFamilyContact contact = new ResFamilyContact();
        contact.setElderlyId(elderly.getElderlyId());
        contact.setFamilyName(request.getFamilyName());
        contact.setRelationship(request.getRelationship());
        contact.setPhone(request.getPhone());
        contact.setWechatOpenid(request.getWechatOpenid());
        contact.setIsGuardian(1);
        contact.setIsEmergency(1);
        familyContactService.save(contact);
        return BaseResponse.success();
    }

    /**
     * 已绑定老人列表
     */
    @GetMapping("/elderly")
    public BaseResponse<List<ResElderly>> boundElderly(
            @RequestParam(required = false) String wechatOpenid,
            @RequestParam(required = false) Long familyUserId) {
        LambdaQueryWrapper<ResFamilyContact> contactWrapper = new LambdaQueryWrapper<>();
        if (wechatOpenid != null && !wechatOpenid.isEmpty()) {
            contactWrapper.eq(ResFamilyContact::getWechatOpenid, wechatOpenid);
        }
        if (familyUserId != null) {
            contactWrapper.eq(ResFamilyContact::getUserId, familyUserId);
        }
        List<Long> elderlyIds = familyContactService.list(contactWrapper).stream()
                .map(ResFamilyContact::getElderlyId).distinct().collect(Collectors.toList());
        if (elderlyIds.isEmpty()) {
            return BaseResponse.success(new java.util.ArrayList<>());
        }
        LambdaQueryWrapper<ResElderly> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(ResElderly::getElderlyId, elderlyIds);
        return BaseResponse.success(elderlyService.list(wrapper));
    }

    /**
     * 健康查看：查看体征数据、健康趋势、护理记录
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
        vitalWrapper.eq(ResHealthRecord::getElderlyId, elderlyId).orderByDesc(ResHealthRecord::getRecordTime).last("LIMIT 30");
        vo.setVitalSigns(healthRecordService.list(vitalWrapper));

        LambdaQueryWrapper<NrsCareTask> careWrapper = new LambdaQueryWrapper<>();
        careWrapper.eq(NrsCareTask::getElderlyId, elderlyId).orderByDesc(NrsCareTask::getCreatedAt).last("LIMIT 20");
        vo.setCareRecords(careTaskService.list(careWrapper));
        return BaseResponse.success(vo);
    }

    /**
     * 每日动态：老人饮食、睡眠、活动、心情每日照护简报
     */
    @GetMapping("/elderly/{elderlyId}/daily")
    public BaseResponse<DailySummaryVO> dailySummary(
            @PathVariable Long elderlyId,
            @RequestParam(required = false) String date) {
        ResElderly elderly = elderlyService.getById(elderlyId);
        if (elderly == null) {
            return BaseResponse.error("老人不存在");
        }
        LocalDate summaryDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        DailySummaryVO vo = new DailySummaryVO();
        vo.setElderlyId(elderlyId);
        vo.setElderlyName(elderly.getElderlyName());
        vo.setSummaryDate(summaryDate);

        LambdaQueryWrapper<DtyMealRecord> mealWrapper = new LambdaQueryWrapper<>();
        mealWrapper.eq(DtyMealRecord::getElderlyId, elderlyId).eq(DtyMealRecord::getMealDate, summaryDate);
        List<DtyMealRecord> meals = mealRecordService.list(mealWrapper);
        vo.setDietSummary(meals.stream().map(DtyMealRecord::getMenuDescription).collect(Collectors.joining("；")));

        LambdaQueryWrapper<NrsNightPatrol> sleepWrapper = new LambdaQueryWrapper<>();
        sleepWrapper.eq(NrsNightPatrol::getElderlyId, elderlyId).eq(NrsNightPatrol::getPatrolDate, summaryDate);
        List<NrsNightPatrol> patrols = nightPatrolService.list(sleepWrapper);
        if (!patrols.isEmpty()) {
            vo.setSleepSummary(patrols.get(0).getSleepQuality());
        }

        LambdaQueryWrapper<NrsCareTask> activityWrapper = new LambdaQueryWrapper<>();
        activityWrapper.eq(NrsCareTask::getElderlyId, elderlyId)
                .ge(NrsCareTask::getCreatedAt, summaryDate.atStartOfDay())
                .lt(NrsCareTask::getCreatedAt, summaryDate.plusDays(1).atStartOfDay())
                .eq(NrsCareTask::getTaskStatus, "COMPLETED");
        List<NrsCareTask> activities = careTaskService.list(activityWrapper);
        vo.setActivitySummary(activities.stream().map(NrsCareTask::getTaskTitle).collect(Collectors.joining("、")));
        vo.setCareRecords(activities);

        LambdaQueryWrapper<ResHealthRecord> vitalWrapper = new LambdaQueryWrapper<>();
        vitalWrapper.eq(ResHealthRecord::getElderlyId, elderlyId)
                .ge(ResHealthRecord::getRecordTime, summaryDate.atStartOfDay())
                .lt(ResHealthRecord::getRecordTime, summaryDate.plusDays(1).atStartOfDay());
        vo.setVitalSigns(healthRecordService.list(vitalWrapper));

        vo.setMoodSummary("良好");
        return BaseResponse.success(vo);
    }

    /**
     * 费用缴纳：查看账单、缴费记录
     */
    @GetMapping("/bills")
    public BaseResponse<PageResponse<FinTransaction>> bills(
            @RequestParam Long elderlyId,
            @RequestParam(required = false) String status,
            PageRequest pageRequest) {
        LambdaQueryWrapper<FinTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinTransaction::getElderlyId, elderlyId);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(FinTransaction::getStatus, status);
        }
        wrapper.orderByDesc(FinTransaction::getTransactionDate);
        Page<FinTransaction> page = transactionService.page(new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize()), wrapper);
        PageResponse<FinTransaction> response = new PageResponse<>();
        BeanUtils.copyProperties(page, response);
        response.setRecords(page.getRecords());
        return BaseResponse.success(response);
    }

    @PostMapping("/bills/{transactionId}/pay")
    public BaseResponse<Void> payBill(@PathVariable Long transactionId) {
        FinTransaction transaction = transactionService.getById(transactionId);
        if (transaction == null) {
            return BaseResponse.error("账单不存在");
        }
        LambdaUpdateWrapper<FinTransaction> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(FinTransaction::getTransactionId, transactionId)
                .set(FinTransaction::getStatus, "PAID")
                .set(FinTransaction::getPaymentMethod, "ONLINE");
        transactionService.update(wrapper);
        return BaseResponse.success();
    }

    /**
     * 预约探望：预约探望时间、登记陪同人员、查看探望记录
     */
    @GetMapping("/visits")
    public BaseResponse<PageResponse<SysMessage>> visits(
            @RequestParam Long elderlyId,
            PageRequest pageRequest) {
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMessage::getRelatedType, "VISIT").eq(SysMessage::getRelatedId, elderlyId);
        wrapper.orderByDesc(SysMessage::getCreatedAt);
        Page<SysMessage> page = messageService.page(new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize()), wrapper);
        PageResponse<SysMessage> response = new PageResponse<>();
        BeanUtils.copyProperties(page, response);
        response.setRecords(page.getRecords());
        return BaseResponse.success(response);
    }

    @PostMapping("/visits")
    public BaseResponse<Void> bookVisit(@RequestBody @Validated VisitRequest request) {
        SysMessage message = new SysMessage();
        message.setReceiverId(request.getFamilyUserId());
        message.setMsgType("VISIT");
        message.setMsgTitle("探望预约");
        message.setMsgContent("预约探望时间：" + request.getVisitTime() + "，陪同人：" + request.getAccompanyPerson());
        message.setRelatedType("VISIT");
        message.setRelatedId(request.getElderlyId());
        messageService.save(message);
        return BaseResponse.success();
    }

    /**
     * 服务评价：对护理服务、膳食、活动评价与建议
     */
    @GetMapping("/evaluations")
    public BaseResponse<PageResponse<QlyEvaluation>> evaluations(
            @RequestParam Long elderlyId,
            PageRequest pageRequest) {
        LambdaQueryWrapper<QlyEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QlyEvaluation::getElderlyId, elderlyId);
        wrapper.orderByDesc(QlyEvaluation::getEvalDate);
        Page<QlyEvaluation> page = evaluationService.page(new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize()), wrapper);
        PageResponse<QlyEvaluation> response = new PageResponse<>();
        BeanUtils.copyProperties(page, response);
        response.setRecords(page.getRecords());
        return BaseResponse.success(response);
    }

    @PostMapping("/evaluations")
    public BaseResponse<Void> submitEvaluation(@RequestBody @Validated EvaluationRequest request) {
        QlyEvaluation evaluation = new QlyEvaluation();
        BeanUtils.copyProperties(request, evaluation);
        if (evaluation.getEvalDate() == null) {
            evaluation.setEvalDate(LocalDate.now());
        }
        evaluationService.save(evaluation);
        return BaseResponse.success();
    }

    /**
     * 消息通知
     */
    @GetMapping("/messages")
    public BaseResponse<PageResponse<SysMessage>> messages(
            @RequestParam Long receiverId,
            @RequestParam(required = false) Integer isRead,
            PageRequest pageRequest) {
        LambdaQueryWrapper<SysMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMessage::getReceiverId, receiverId);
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

    /**
     * 在线沟通/紧急联系：获取机构联系人
     */
    @GetMapping("/contacts")
    public BaseResponse<Map<String, Object>> contacts(@RequestParam Long orgId) {
        Map<String, Object> result = new HashMap<>();
        SysOrganization org = organizationService.getById(orgId);
        if (org != null) {
            result.put("orgName", org.getOrgName());
            result.put("orgPhone", org.getContactPhone());
            result.put("orgAddress", org.getAddress());
        }
        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(SysUser::getOrgId, orgId).eq(SysUser::getUserType, "STAFF").last("LIMIT 10");
        result.put("staffList", userService.list(userWrapper));
        return BaseResponse.success(result);
    }
}
