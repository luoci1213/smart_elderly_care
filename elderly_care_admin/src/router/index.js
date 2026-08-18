import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import LoginView from '@/views/login/LoginView.vue'
import MainLayout from '@/views/layout/MainLayout.vue'

const PlaceholderView = () => import('@/views/common/PlaceholderView.vue')
const GenericCrudView = () => import('@/views/institution/GenericCrudView.vue')

// 机构端真实页面
const InstElderly = () => import('@/views/institution/ElderlyView.vue')
const InstElderlyArchive = () => import('@/views/institution/ElderlyArchiveView.vue')
const InstElderlySchedule = () => import('@/views/institution/ElderlyScheduleView.vue')
const InstElderlyTaskPlan = () => import('@/views/institution/ElderlyTaskPlanView.vue')
const InstElderlyForm = () => import('@/views/institution/ElderlyFormView.vue')
const InstBooking = () => import('@/views/institution/BookingView.vue')
const InstBookingDetail = () => import('@/views/institution/BookingDetailView.vue')
const InstHealth = () => import('@/views/institution/HealthRecordListView.vue')
const InstMedication = () => import('@/views/institution/MedicationView.vue')
const InstMeal = () => import('@/views/institution/MealView.vue')
const InstCare = () => import('@/views/institution/CareView.vue')
const InstBed = () => import('@/views/institution/BedView.vue')
const InstFloor = () => import('@/views/institution/FloorView.vue')
const InstRoom = () => import('@/views/institution/RoomView.vue')
const InstCheckIn = () => import('@/views/institution/CheckInView.vue')
const InstAdmissionDetail = () => import('@/views/institution/AdmissionDetailView.vue')
const InstOrderConfirm = () => import('@/views/institution/OrderConfirmView.vue')
const InstCheckOut = () => import('@/views/institution/CheckOutView.vue')
const InstWardRound = () => import('@/views/institution/WardRoundListView.vue')
const InstFinance = () => import('@/views/institution/FinanceView.vue')
const InstOuting = () => import('@/views/institution/OutingView.vue')
const InstOutingRegister = () => import('@/views/institution/OutingRegisterView.vue')
const InstOutingRegisterDetail = () => import('@/views/institution/OutingRegisterDetailView.vue')
const InstOutingApplyDetail = () => import('@/views/institution/OutingApplyDetailView.vue')
const InstOutingApprovalDetail = () => import('@/views/institution/OutingApprovalDetailView.vue')
const InstOutingApproval = () => import('@/views/institution/OutingApprovalView.vue')
const InstApproval = () => import('@/views/institution/ApprovalView.vue')
const InstApprovalSetting = () => import('@/views/institution/ApprovalSettingView.vue')
const InstApprovalFlowDetail = () => import('@/views/institution/ApprovalFlowDetailView.vue')
const InstStaff = () => import('@/views/institution/StaffView.vue')
const DepartmentView = () => import('@/views/institution/DepartmentView.vue')
const PositionView = () => import('@/views/institution/PositionView.vue')
const EmployeeView = () => import('@/views/institution/EmployeeView.vue')
const InstFamily = () => import('@/views/institution/FamilyView.vue')
const InstReferrer = () => import('@/views/institution/ReferrerView.vue')
const InstPartnerOrg = () => import('@/views/institution/PartnerOrgView.vue')
const InstComplaintSuggestion = () => import('@/views/institution/ComplaintSuggestionView.vue')
const InstComplaintSuggestionDetail = () => import('@/views/institution/ComplaintSuggestionDetailView.vue')
const InstCollection = () => import('@/views/institution/CollectionView.vue')
const InstCollectionDetail = () => import('@/views/institution/CollectionBillDetailView.vue')
const InstAdmissionFee = () => import('@/views/institution/AdmissionFeeView.vue')
const InstDischargeSettlement = () => import('@/views/institution/DischargeSettlementView.vue')
const InstSalarySettlement = () => import('@/views/institution/SalarySettlementView.vue')
const InstSalaryDetail = () => import('@/views/institution/SalaryDetailView.vue')
const InstCaregiverSalary = () => import('@/views/institution/CaregiverSalaryView.vue')
const InstCaregiverSalaryDetail = () => import('@/views/institution/CaregiverSalaryDetailView.vue')
const InstTaskRewardSettings = () => import('@/views/institution/TaskRewardSettingsView.vue')
const InstTaskBoard = () => import('@/views/institution/TaskBoardView.vue')
const InstHandoverRecord = () => import('@/views/institution/HandoverView.vue')
const InstHandoverDetail = () => import('@/views/institution/HandoverDetailView.vue')
const InstNightPatrol = () => import('@/views/institution/NightPatrolView.vue')
const InstBedChange = () => import('@/views/institution/BedChangeView.vue')
const InstBedChangeApproval = () => import('@/views/institution/BedChangeApprovalView.vue')
const InstBedChangeApprovalDetail = () => import('@/views/institution/BedChangeApprovalDetailView.vue')
const InstCareLevelChangeApproval = () => import('@/views/institution/CareLevelChangeApprovalView.vue')
const InstCareLevelChangeApprovalDetail = () => import('@/views/institution/CareLevelChangeApprovalDetailView.vue')
const InstPatrolAddress = () => import('@/views/institution/PatrolAddressView.vue')
const InstSpiritualComfort = () => import('@/views/institution/SpiritualComfortView.vue')
const InstElderlyEntertainment = () => import('@/views/institution/ElderlyEntertainmentView.vue')
const InstElderlyMorningExercise = () => import('@/views/institution/ElderlyMorningExerciseView.vue')
const InstLaundryMissing = () => import('@/views/institution/LaundryMissingView.vue')

// 采购申请相关页面
const ProcurementList = () => import('@/views/institution/ProcurementListView.vue')
const ProcurementCreate = () => import('@/views/institution/ProcurementCreateView.vue')
const ProcurementDetail = () => import('@/views/institution/ProcurementDetailView.vue')

// 潜在客户相关页面
const PotentialCustomerList = () => import('@/views/institution/PotentialCustomerListView.vue')
const PotentialCustomerCreate = () => import('@/views/institution/PotentialCustomerCreateView.vue')
const PotentialCustomerDetail = () => import('@/views/institution/PotentialCustomerDetailView.vue')
const PotentialCustomerConsult = () => import('@/views/institution/PotentialCustomerConsultView.vue')

// 用药登记相关页面
const MedRegisterList = () => import('@/views/institution/MedicationRegisterView.vue')
const MedDetailList = () => import('@/views/institution/MedicationDetailView.vue')
const MedAdd = () => import('@/views/institution/MedicationAddView.vue')
const MedView = () => import('@/views/institution/MedicationViewDetail.vue')
const InstAddOuting = () => import('@/views/institution/AddOutingView.vue')

// 运营端真实页面
const OpTenant = () => import('@/views/operation/TenantView.vue')
const OpOrg = () => import('@/views/operation/OrgView.vue')
const OpPackage = () => import('@/views/operation/PackageView.vue')
const OpDict = () => import('@/views/operation/DictView.vue')
const OpNotice = () => import('@/views/operation/NoticeView.vue')
const OpMonitor = () => import('@/views/operation/MonitorView.vue')
const OpDashboard = () => import('@/views/operation/DashboardView.vue')
const OpFinance = () => import('@/views/operation/FinanceView.vue')

// 中心端真实页面
const CenterStandard = () => import('@/views/center/StandardView.vue')
const CenterStaff = () => import('@/views/center/StaffView.vue')
const CenterAttendance = () => import('@/views/center/AttendanceView.vue')
const CenterProcurement = () => import('@/views/center/ProcurementView.vue')
const CenterReport = () => import('@/views/center/ReportView.vue')
const CenterQuality = () => import('@/views/center/QualityView.vue')
const CenterOrgManage = () => import('@/views/center/OrgManageView.vue')
const CenterIngredient = () => import('@/views/center/IngredientManageView.vue')
const InstAdminInspection = () => import('@/views/institution/AdminInspectionView.vue')
const InstAdminInspectionDetail = () => import('@/views/institution/AdminInspectionDetailView.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: LoginView,
    meta: { public: true }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: (to) => {
      const role = useUserStore().role
      if (role === 'operation') return '/operation/dashboard'
      if (role === 'institution') return '/institution/elderly'
      if (role === 'center') return '/center/home'
      return '/login'
    },
    children: [

      // ========== 机构端（养老管理端）==========
      // ---------- 任务管理 ----------
      {
        path: 'institution/task-board',
        name: 'InstTaskBoard',
        component: InstTaskBoard,
        meta: { title: '任务看板', module: '任务管理', moduleIcon: 'Document', icon: 'List', role: 'institution' }
      },
      {
        path: 'institution/handover-record',
        name: 'InstHandoverRecord',
        component: InstHandoverRecord,
        meta: { title: '交接记录', module: '任务管理', icon: 'Switch', role: 'institution' }
      },
      {
        path: 'institution/handover-detail',
        name: 'InstHandoverDetail',
        component: InstHandoverDetail,
        meta: { title: '查看明细', hidden: true, role: 'institution' }
      },
      // ---------- 养老护理 ----------
      {
        path: 'institution/night-patrol',
        name: 'InstNightPatrol',
        component: InstNightPatrol,
        meta: { title: '夜巡管理', module: '养老护理', moduleIcon: 'Umbrella', group: '护理管理', icon: 'Moon', role: 'institution' }
      },
      {
        path: 'institution/patrol-address',
        name: 'InstPatrolAddress',
        component: InstPatrolAddress,
        meta: { title: '地址管理', hidden: true, role: 'institution', breadcrumb: [{ title: '夜巡管理', link: '/institution/night-patrol' }, { title: '地址管理' }] }
      },
      {
        path: 'institution/bed-change',
        name: 'InstBedChange',
        component: InstBedChange,
        meta: { title: '床位更换', module: '养老护理', group: '护理管理', icon: 'Refresh', role: 'institution' }
      },
      {
        path: 'institution/outing-apply',
        name: 'InstOutingApply',
        component: InstOuting,
        meta: { title: '外出申请', module: '养老护理', group: '外出管理', icon: 'Promotion', role: 'institution' }
      },
      {
        path: 'institution/outing-add',
        name: 'InstAddOuting',
        component: InstAddOuting,
        meta: { title: '新增外出', hidden: true, role: 'institution', breadcrumb: [{ title: '外出管理', link: '/institution/outing-apply' }, { title: '新增外出' }] }
      },
      {
        path: 'institution/outing',
        name: 'InstOutingRegister',
        component: InstOutingRegister,
        meta: { title: '外出登记', module: '养老护理', group: '外出管理', icon: 'Position', role: 'institution' }
      },
      {
        path: 'institution/outing-register/:id',
        name: 'InstOutingRegisterDetail',
        component: InstOutingRegisterDetail,
        meta: { title: '跟踪日志', hidden: true, role: 'institution', breadcrumb: [{ title: '外出管理', link: '/institution/outing' }, { title: '外出登记' }, { title: '跟踪日志' }] }
      },
      {
        path: 'institution/outing-apply/:id',
        name: 'InstOutingApplyDetail',
        component: InstOutingApplyDetail,
        meta: { title: '外出申请详情', hidden: true, role: 'institution', breadcrumb: [{ title: '外出管理', link: '/institution/outing-apply' }, { title: '外出申请详情' }] }
      },
      {
        path: 'institution/spiritual-comfort',
        name: 'InstSpiritualComfort',
        component: InstSpiritualComfort,
        meta: { title: '精神慰藉', module: '养老护理', group: '院内活动', icon: 'ChatDotRound', role: 'institution' }
      },
      {
        path: 'institution/elderly-entertainment',
        name: 'InstElderlyEntertainment',
        component: InstElderlyEntertainment,
        meta: { title: '老人文娱', module: '养老护理', group: '院内活动', icon: 'MagicStick', role: 'institution' }
      },
      {
        path: 'institution/elderly-morning-exercise',
        name: 'InstElderlyMorningExercise',
        component: InstElderlyMorningExercise,
        meta: { title: '老人晨练', module: '养老护理', group: '院内活动', icon: 'Sunrise', role: 'institution' }
      },
      {
        path: 'institution/laundry-missing',
        name: 'InstLaundryMissing',
        component: InstLaundryMissing,
        meta: { title: '错衣缺衣', module: '养老护理', group: '洗衣服务', icon: 'Goods', role: 'institution' }
      },
      // ---------- 医护管理 ----------
      {
        path: 'institution/medication-register',
        name: 'InstMedicationRegister',
        component: MedRegisterList,
        meta: { title: '用药登记', module: '医护管理', moduleIcon: 'FirstAidKit', group: '委托用药', icon: 'MedicineBox', role: 'institution' }
      },
      {
        path: 'institution/medication-detail',
        name: 'InstMedicationDetail',
        component: MedDetailList,
        meta: { title: '用药登记详情', hidden: true, module: '医护管理', group: '委托用药', icon: 'MedicineBox', role: 'institution', breadcrumb: [{ title: '用药登记', link: '/institution/medication-register' }, { title: '用药登记详情' }] }
      },
      {
        path: 'institution/medication-add',
        name: 'InstMedicationAdd',
        component: MedAdd,
        meta: { title: '新增用药登记', hidden: true, module: '医护管理', group: '委托用药', icon: 'MedicineBox', role: 'institution', breadcrumb: (route) => [{ title: '用药登记', link: '/institution/medication-register' }, { title: '用药登记详情' }, { title: route.query.mode === 'edit' ? '编辑用药登记' : '新增用药登记' }] }
      },
      {
        path: 'institution/medication-view',
        name: 'InstMedicationView',
        component: MedView,
        meta: { title: '用药登记查看', hidden: true, module: '医护管理', group: '委托用药', icon: 'MedicineBox', role: 'institution', breadcrumb: [{ title: '用药登记', link: '/institution/medication-register' }, { title: '用药登记详情' }, { title: '用药登记查看' }] }
      },
      {
        path: 'institution/medication-plan',
        name: 'InstMedicationPlan',
        component: () => import('@/views/institution/MedicationPlanView.vue'),
        meta: { title: '用药计划', module: '医护管理', group: '委托用药', icon: 'Calendar', role: 'institution' }
      },
      {
        path: 'institution/medication-plan-setting',
        name: 'InstMedicationPlanSetting',
        component: () => import('@/views/institution/MedicationPlanSettingView.vue'),
        meta: { title: '用药计划设置', hidden: true, module: '医护管理', group: '委托用药', icon: 'Calendar', role: 'institution', breadcrumb: [{ title: '用药计划', link: '/institution/medication-plan' }, { title: '用药计划设置' }] }
      },
      {
        path: 'institution/health-archive',
        name: 'InstHealthArchive',
        component: InstHealth,
        meta: { title: '健康档案', module: '医护管理', icon: 'FirstAidKit', role: 'institution' }
      },
      {
        path: 'institution/health-archive-detail',
        name: 'InstHealthArchiveDetail',
        component: () => import('@/views/institution/HealthRecordDetailView.vue'),
        meta: { title: '健康档案管理', hidden: true, module: '医护管理', icon: 'FirstAidKit', role: 'institution', breadcrumb: [{ title: '健康档案', link: '/institution/health-archive' }, { title: '健康档案管理' }] }
      },
      {
        path: 'institution/examination-report-detail',
        name: 'InstExaminationReportDetail',
        component: () => import('@/views/institution/ExaminationReportDetailView.vue'),
        meta: { title: '查看体检报告详情', hidden: true, module: '医护管理', icon: 'FirstAidKit', role: 'institution', breadcrumb: [{ title: '体检报告记录', link: '/institution/health-archive' }, { title: '查看体检报告详情' }] }
      },
      {
        path: 'institution/doctor-round',
        name: 'InstDoctorRound',
        component: InstWardRound,
        meta: { title: '医生查房记录', module: '医护管理', group: '查房管理', icon: 'View', role: 'institution' }
      },
      {
        path: 'institution/ward-round-detail',
        name: 'InstWardRoundDetail',
        component: () => import('@/views/institution/WardRoundDetailView.vue'),
        meta: { title: '医生查房记录 / 详情', hidden: true, module: '医护管理', icon: 'View', role: 'institution', breadcrumb: [{ title: '医生查房记录', link: '/institution/doctor-round' }, { title: '详情' }] }
      },
      {
        path: 'institution/nurse-measure',
        name: 'InstNurseMeasure',
        component: () => import('@/views/institution/NurseMeasurementView.vue'),
        meta: { title: '护士测量记录', module: '医护管理', group: '查房管理', icon: 'Odometer', role: 'institution' }
      },
      // ---------- 后勤管理 ----------
      {
        path: 'institution/procurement',
        name: 'InstProcurement',
        component: ProcurementList,
        meta: { title: '采购申请', module: '后勤管理', moduleIcon: 'Box', icon: 'ShoppingCart', role: 'institution' }
      },
      {
        path: 'institution/procurement/create',
        name: 'InstProcurementCreate',
        component: ProcurementCreate,
        meta: { title: '创建采购申请', module: '后勤管理', moduleIcon: 'Box', role: 'institution', hidden: true, breadcrumb: [{ title: '采购申请', link: '/institution/procurement' }, { title: '创建采购申请' }] }
      },
      {
        path: 'institution/procurement/edit/:id',
        name: 'InstProcurementEdit',
        component: ProcurementCreate,
        meta: { title: '编辑采购申请', module: '后勤管理', moduleIcon: 'Box', role: 'institution', hidden: true, breadcrumb: [{ title: '采购申请', link: '/institution/procurement' }, { title: '编辑采购申请' }] }
      },
      {
        path: 'institution/procurement/detail/:id',
        name: 'InstProcurementDetail',
        component: ProcurementDetail,
        meta: { title: '收货验收', module: '后勤管理', moduleIcon: 'Box', role: 'institution', hidden: true, breadcrumb: [{ title: '采购申请', link: '/institution/procurement' }, { title: '收货验收' }] }
      },
      // ---------- 市场销售 ----------
      {
        path: 'institution/potential-customer',
        name: 'InstPotentialCustomer',
        component: PotentialCustomerList,
        meta: { title: '潜在客户', module: '市场销售', moduleIcon: 'ShoppingCart', icon: 'User', role: 'institution' }
      },
      {
        path: 'institution/potential-customer/create',
        name: 'InstPotentialCustomerCreate',
        component: PotentialCustomerCreate,
        meta: { title: '新增潜在客户', module: '市场销售', role: 'institution', hidden: true, breadcrumb: [{ title: '潜在客户', link: '/institution/potential-customer' }, { title: '新增潜在客户' }] }
      },
      {
        path: 'institution/potential-customer/edit/:id',
        name: 'InstPotentialCustomerEdit',
        component: PotentialCustomerCreate,
        meta: { title: '编辑潜在客户', module: '市场销售', role: 'institution', hidden: true, breadcrumb: [{ title: '潜在客户', link: '/institution/potential-customer' }, { title: '编辑潜在客户' }] }
      },
      {
        path: 'institution/potential-customer/detail/:id',
        name: 'InstPotentialCustomerDetail',
        component: PotentialCustomerDetail,
        meta: { title: '详情', module: '市场销售', role: 'institution', hidden: true, breadcrumb: [{ title: '潜在客户', link: '/institution/potential-customer' }, { title: '客户详情' }] }
      },
      {
        path: 'institution/potential-customer/consult/:id',
        name: 'InstPotentialCustomerConsult',
        component: PotentialCustomerConsult,
        meta: { title: '咨询记录', module: '市场销售', role: 'institution', hidden: true, breadcrumb: [{ title: '潜在客户', link: '/institution/potential-customer' }, { title: '咨询记录' }] }
      },
      {
        path: 'institution/elderly',
        name: 'InstElderly',
        component: InstElderly,
        meta: { title: '老人管理', module: '市场销售', group: '出入院管理', icon: 'UserFilled', role: 'institution' }
      },
      {
        path: 'institution/elderly/archive',
        name: 'InstElderlyArchive',
        component: InstElderlyArchive,
        meta: { title: '档案管理', hidden: true, module: '市场销售', group: '出入院管理', icon: 'FolderOpened', role: 'institution', breadcrumb: [{ title: '老人管理', link: '/institution/elderly' }, { title: '档案管理' }] }
      },
      {
        path: 'institution/elderly/form',
        name: 'InstElderlyForm',
        component: InstElderlyForm,
        meta: { title: isEdit => isEdit?.query?.elderlyId ? '编辑老人' : '新增老人', hidden: true, module: '市场销售', group: '出入院管理', icon: 'EditPen', role: 'institution', breadcrumb: [{ title: '老人管理', link: '/institution/elderly' }, { title: (route) => route.query.elderlyId ? '编辑老人' : '新增老人' }] }
      },
      {
        path: 'institution/elderly/schedule',
        name: 'InstElderlySchedule',
        component: InstElderlySchedule,
        meta: { title: '排班管理', hidden: true, module: '市场销售', group: '出入院管理', icon: 'Calendar', role: 'institution', breadcrumb: [{ title: '老人管理', link: '/institution/elderly' }, { title: '排班管理' }] }
      },
      {
        path: 'institution/elderly/task-plan',
        name: 'InstElderlyTaskPlan',
        component: InstElderlyTaskPlan,
        meta: { title: '计划任务', hidden: true, module: '市场销售', group: '出入院管理', icon: 'List', role: 'institution', breadcrumb: [{ title: '老人管理', link: '/institution/elderly' }, { title: '计划任务' }] }
      },
      {
        path: 'institution/booking',
        name: 'InstBooking',
        component: InstBooking,
        meta: { title: '预定登记', module: '市场销售', group: '出入院管理', icon: 'Tickets', role: 'institution' }
      },
      {
        path: 'institution/booking/detail/:id',
        name: 'InstBookingDetail',
        component: InstBookingDetail,
        meta: { title: '预定详情', hidden: true, module: '市场销售', group: '出入院管理', role: 'institution', breadcrumb: [{ title: '预定登记', link: '/institution/booking' }, { title: '预定详情' }] }
      },
      {
        path: 'institution/check-in',
        name: 'InstCheckIn',
        component: InstCheckIn,
        meta: { title: '入院管理', module: '市场销售', group: '出入院管理', icon: 'EditPen', role: 'institution' }
      },
      {
        path: 'institution/admission/detail/:id',
        name: 'InstAdmissionDetail',
        component: InstAdmissionDetail,
        meta: { title: '入院详情', hidden: true, module: '市场销售', group: '出入院管理', role: 'institution', breadcrumb: [{ title: '入院管理', link: '/institution/check-in' }, { title: '入院详情' }] }
      },
      {
        path: 'institution/admission/order',
        name: 'InstOrderConfirm',
        component: InstOrderConfirm,
        meta: { title: '新增入住', hidden: true, module: '市场销售', group: '出入院管理', role: 'institution', breadcrumb: [{ title: '入住管理' }, { title: '新增入住' }] }
      },
      {
        path: 'institution/check-out',
        name: 'InstCheckOut',
        component: InstCheckOut,
        meta: { title: '出院管理', module: '市场销售', group: '出入院管理', icon: 'CircleClose', role: 'institution' }
      },
      {
        path: 'institution/discharge/detail',
        name: 'InstDischargeDetail',
        component: () => import('@/views/institution/DischargeDetailView.vue'),
        meta: { title: '出院详情', hidden: true, role: 'institution', breadcrumb: [{ title: '出院管理', link: '/institution/check-out' }, { title: '出院详情' }] }
      },
      {
        path: 'institution/care-level-change',
        name: 'InstCareLevelChange',
        component: () => import('@/views/institution/CareLevelChangeView.vue'),
        meta: { title: '护理等级变更', module: '市场销售', group: '出入院管理', icon: 'Histogram', role: 'institution' }
      },
      {
        path: 'institution/care-level-change/detail',
        name: 'InstCareLevelChangeDetail',
        component: () => import('@/views/institution/CareLevelChangeDetailView.vue'),
        meta: { title: '护理等级变更详情', hidden: true, role: 'institution', breadcrumb: [{ title: '护理等级变更', link: '/institution/care-level-change' }, { title: '详情' }] }
      },
      {
        path: 'institution/recommender',
        name: 'InstRecommender',
        component: InstReferrer,
        meta: { title: '推荐人管理', module: '市场销售', group: '关系管理', icon: 'Connection', role: 'institution' }
      },
      {
        path: 'institution/partner-org',
        name: 'InstPartnerOrg',
        component: InstPartnerOrg,
        meta: { title: '合作组织管理', module: '市场销售', group: '关系管理', icon: 'OfficeBuilding', role: 'institution' }
      },
      {
        path: 'institution/admin-inspection',
        name: 'InstAdminInspection',
        component: InstAdminInspection,
        meta: { title: '行政查房', module: '市场销售', group: '服务质量', icon: 'Search', role: 'institution' }
      },
      {
        path: 'institution/admin-inspection/detail',
        name: 'InstAdminInspectionDetail',
        component: InstAdminInspectionDetail,
        meta: {
          title: '行政查房详情',
          hidden: true,
          role: 'institution',
          breadcrumb: [
            { title: '行政查房', link: '/institution/admin-inspection' },
            { title: '查看行政查房' }
          ]
        }
      },
      {
        path: 'institution/complaint-suggestion',
        name: 'InstComplaintSuggestion',
        component: InstComplaintSuggestion,
        meta: { title: '投诉建议', module: '市场销售', group: '服务质量', icon: 'ChatDotRound', role: 'institution' }
      },
      {
        path: 'institution/complaint-suggestion/detail',
        name: 'InstComplaintSuggestionDetail',
        component: InstComplaintSuggestionDetail,
        meta: {
          title: '投诉建议详情',
          hidden: true,
          role: 'institution',
          breadcrumb: [
            { title: '投诉建议', link: '/institution/complaint-suggestion' },
            { title: '投诉建议详情' }
          ]
        }
      },
      // ---------- 财务收支 ----------
      {
        path: 'institution/collection',
        name: 'InstCollection',
        component: InstCollection,
        meta: { title: '催收管理', module: '财务收支', moduleIcon: 'Coin', group: '业务收支管理', icon: 'Warning', role: 'institution' }
      },
      {
        path: 'institution/collection/detail',
        name: 'InstCollectionDetail',
        component: InstCollectionDetail,
        meta: {
          title: '结算单明细',
          hidden: true,
          role: 'institution',
          breadcrumb: [
            { title: '催收管理', link: '/institution/collection' },
            { title: '结算单明细' }
          ]
        }
      },
      {
        path: 'institution/admission-fee',
        name: 'InstAdmissionFee',
        component: InstAdmissionFee,
        meta: { title: '入院费用核定管理', module: '财务收支', group: '业务收支管理', icon: 'Money', role: 'institution' }
      },
      {
        path: 'institution/discharge-settlement',
        name: 'InstDischargeSettlement',
        component: InstDischargeSettlement,
        meta: { title: '出院结算', module: '财务收支', group: '业务收支管理', icon: 'Wallet', role: 'institution' }
      },
      {
        path: 'institution/salary-settlement',
        name: 'InstSalarySettlement',
        component: InstSalarySettlement,
        meta: { title: '薪资福利结算', module: '财务收支', group: '运作收支管理', icon: 'Money', role: 'institution' }
      },
      {
        path: 'institution/salary-detail',
        name: 'InstSalaryDetail',
        component: InstSalaryDetail,
        meta: { title: '薪资明细', module: '财务收支', hidden: true, breadcrumb: [{ title: '薪资福利结算', link: '/institution/salary-settlement' }, { title: '薪资明细' }], role: 'institution' }
      },
      // ---------- 人事行政管理 ----------
      {
        path: 'institution/department',
        name: 'InstDepartment',
        component: DepartmentView,
        meta: { title: '部门管理', module: '人事行政管理', group: '人事管理', icon: 'Management', role: 'institution' }
      },
      {
        path: 'institution/post',
        name: 'InstPost',
        component: PositionView,
        meta: { title: '岗位管理', module: '人事行政管理', group: '人事管理', icon: 'Postcard', role: 'institution' }
      },
      {
        path: 'institution/employee',
        name: 'InstEmployee',
        component: EmployeeView,
        meta: { title: '员工管理', module: '人事行政管理', group: '人事管理', icon: 'Avatar', role: 'institution' }
      },
      {
        path: 'institution/caregiver-salary',
        name: 'InstCaregiverSalary',
        component: InstCaregiverSalary,
        meta: { title: '护工薪资管理', module: '人事行政管理', group: '薪资管理', icon: 'Money', role: 'institution' }
      },
      {
        path: 'institution/caregiver-salary-detail',
        name: 'InstCaregiverSalaryDetail',
        component: InstCaregiverSalaryDetail,
        meta: { title: '薪资明细', module: '人事行政管理', hidden: true, breadcrumb: [{ title: '护工薪资管理', link: '/institution/caregiver-salary' }, { title: '薪资明细' }], role: 'institution' }
      },
      {
        path: 'institution/task-reward',
        name: 'InstTaskReward',
        component: InstTaskRewardSettings,
        meta: { title: '任务奖励设置', module: '人事行政管理', group: '薪资管理', icon: 'Trophy', role: 'institution' }
      },
      // ---------- 审批管理 ----------
      {
        path: 'institution/bed-change-approval',
        name: 'InstBedChangeApproval',
        component: InstBedChangeApproval,
        meta: { title: '床位更换申请审批', module: '审批管理', moduleIcon: 'Stamp', icon: 'Refresh', role: 'institution' }
      },
      {
        path: 'institution/bed-change-approval-detail',
        name: 'InstBedChangeApprovalDetail',
        component: InstBedChangeApprovalDetail,
        meta: { title: '床位更换详情', module: '审批管理', hidden: true, breadcrumb: [{ title: '床位更换申请审批', link: '/institution/bed-change-approval' }, { title: '详情' }], role: 'institution' }
      },
      {
        path: 'institution/outing-apply-approval',
        name: 'InstOutingApplyApproval',
        component: InstOutingApproval,
        meta: { title: '外出申请审批', module: '审批管理', icon: 'CircleCheck', role: 'institution' }
      },
      {
        path: 'institution/outing-apply-approval/:id',
        name: 'InstOutingApprovalDetail',
        component: InstOutingApprovalDetail,
        meta: { title: '详情', hidden: true, role: 'institution', breadcrumb: [{ title: '外出申请审批', link: '/institution/outing-apply-approval' }, { title: '详情' }] }
      },
      {
        path: 'institution/care-level-approval',
        name: 'InstCareLevelChangeApproval',
        component: InstCareLevelChangeApproval,
        meta: { title: '护理等级变更审批', module: '审批管理', icon: 'Finished', role: 'institution' }
      },
      {
        path: 'institution/care-level-approval/:id',
        name: 'InstCareLevelChangeApprovalDetail',
        component: InstCareLevelChangeApprovalDetail,
        meta: { title: '详情', hidden: true, role: 'institution', breadcrumb: [{ title: '护理等级变更审批', link: '/institution/care-level-approval' }, { title: '详情' }] }
      },
      // ---------- 基础设置 ----------
      {
        path: 'institution/caregiver-manage',
        name: 'InstCaregiverManage',
        component: () => import('@/views/institution/CaregiverManageView.vue'),
        meta: { title: '护工管理', module: '基础设置', moduleIcon: 'Setting', group: '护理设置', icon: 'Avatar', role: 'institution' }
      },
      {
        path: 'institution/care-service',
        name: 'InstCareService',
        component: () => import('@/views/institution/CareServiceView.vue'),
        meta: { title: '护理服务', module: '基础设置', group: '护理设置', icon: 'Service', role: 'institution' }
      },
      {
        path: 'institution/care-level',
        name: 'InstCareLevel',
        component: () => import('@/views/institution/CareLevelView.vue'),
        meta: { title: '护理等级', module: '基础设置', group: '护理设置', icon: 'Histogram', role: 'institution' }
      },
      {
        path: 'institution/care-level-config',
        name: 'InstCareLevelConfig',
        component: () => import('@/views/institution/CareLevelConfigView.vue'),
        meta: {
          title: '配置护理项目',
          hidden: true,
          module: '基础设置',
          group: '护理设置',
          icon: 'SetUp',
          role: 'institution',
          breadcrumb: [
            { title: '护理等级', link: '/institution/care-level' },
            { title: '配置护理项目' }
          ]
        }
      },
      {
        path: 'institution/care-item',
        name: 'InstCareItem',
        component: () => import('@/views/institution/CareItemManageView.vue'),
        meta: { title: '护理项目', module: '基础设置', group: '护理设置', icon: 'SetUp', role: 'institution' }
      },
      {
        path: 'institution/care-item-config',
        name: 'InstCareItemConfig',
        component: () => import('@/views/institution/CareItemConfigView.vue'),
        meta: {
          title: '配置服务',
          hidden: true,
          module: '基础设置',
          group: '护理设置',
          icon: 'SetUp',
          role: 'institution',
          breadcrumb: [
            { title: '护理项目', link: '/institution/care-item' },
            { title: '配置服务' }
          ]
        }
      },
      {
        path: 'institution/floor-manage',
        name: 'InstFloorManage',
        component: InstFloor,
        meta: { title: '楼层管理', module: '基础设置', group: '建筑管理', icon: 'OfficeBuilding', role: 'institution' }
      },
      {
        path: 'institution/room-manage',
        name: 'InstRoomManage',
        component: InstRoom,
        meta: { title: '房间管理', module: '基础设置', group: '建筑管理', icon: 'HomeFilled', role: 'institution' }
      },
      {
        path: 'institution/bed-manage',
        name: 'InstBedManage',
        component: InstBed,
        meta: { title: '床位管理', module: '基础设置', group: '建筑管理', icon: 'House', role: 'institution' }
      },
      {
        path: 'institution/approval-setting',
        name: 'InstApprovalSetting',
        component: InstApprovalSetting,
        meta: { title: '审批设置', module: '基础设置', icon: 'Setting', role: 'institution' }
      },
      {
        path: 'institution/approval-flow-detail',
        name: 'InstApprovalFlowDetail',
        component: InstApprovalFlowDetail,
        meta: { title: '配置审批流程', module: '基础设置', hidden: true, breadcrumb: ['审批设置', '配置审批流程'], role: 'institution' }
      },
      {
        path: 'institution/form-component',
        name: 'InstFormComponent',
        component: () => import('@/views/institution/FormComponentView.vue'),
        meta: { title: '表单组件', module: '基础设置', icon: 'Document', role: 'institution' }
      },
      {
        path: 'institution/form-builder',
        name: 'InstFormBuilder',
        component: () => import('@/views/institution/FormBuilderView.vue'),
        meta: { title: '新增表单', module: '基础设置', hidden: true, breadcrumb: ['表单管理', '新增表单'], role: 'institution' }
      },
      {
        path: 'institution/room-type',
        name: 'InstRoomType',
        component: () => import('@/views/institution/RoomTypeView.vue'),
        meta: { title: '房型管理', module: '基础设置', group: '数据字典', icon: 'Grid', role: 'institution' }
      },
      {
        path: 'institution/account-setting',
        name: 'InstAccountSetting',
        component: () => import('@/views/institution/AccountSettingView.vue'),
        meta: { title: '账号设置', module: '基础设置', icon: 'Tools', role: 'institution' }
      },

      // ========== 运营端 ==========
      // 首页
      {
        path: 'operation/dashboard',
        name: 'OpDashboard',
        component: OpDashboard,
        meta: {
          title: '首页',
          icon: 'HomeFilled',
          role: 'operation'
        }
      },
      // 机构管理
      {
        path: 'operation/org',
        name: 'OpOrg',
        component: OpOrg,
        meta: {
          title: '机构管理',
          icon: 'OfficeBuilding',
          role: 'operation'
        }
      },
      {
        path: 'operation/org-form',
        name: 'OpOrgForm',
        component: () => import('@/views/operation/OrgFormView.vue'),
        meta: {
          title: '新增机构',
          icon: 'OfficeBuilding',
          role: 'operation',
          hidden: true,
          breadcrumb: [
            { title: '机构管理', link: '/operation/org' },
            { title: '新增机构' }
          ]
        }
      },
      // 账号设置（分组）
      {
        path: 'operation/account-manage',
        name: 'OpAccountManage',
        component: () => import('@/views/operation/AccountManageView.vue'),
        meta: {
          title: '账号管理',
          group: '账号设置',
          groupIcon: 'Setting',
          icon: 'UserFilled',
          role: 'operation'
        }
      },
      {
        path: 'operation/role-manage',
        name: 'OpRoleManage',
        component: () => import('@/views/operation/RoleManageView.vue'),
        meta: {
          title: '角色管理',
          group: '账号设置',
          groupIcon: 'Setting',
          icon: 'User',
          role: 'operation'
        }
      },
      {
        path: 'operation/role-form',
        name: 'OpRoleForm',
        component: () => import('@/views/operation/RoleFormView.vue'),
        meta: {
          title: '新增角色',
          icon: 'User',
          role: 'operation',
          hidden: true,
          breadcrumb: [
            { title: '角色管理', link: '/operation/role-manage' },
            { title: '新增角色' }
          ]
        }
      },
      {
        path: 'operation/account-setting',
        name: 'OpAccountSetting',
        component: () => import('@/views/operation/AccountSettingView.vue'),
        meta: {
          title: '账号设置',
          group: '账号设置',
          groupIcon: 'Setting',
          icon: 'Tools',
          role: 'operation'
        }
      },

      // ========== 中心端（监管平台）==========
      // 首页（复用运营端 Dashboard）
      {
        path: 'center/home',
        name: 'CenterHome',
        component: OpDashboard,
        meta: {
          title: '首页',
          icon: 'HomeFilled',
          role: 'center'
        }
      },
      // 分机构管理（独立一级）
      {
        path: 'center/org-manage',
        name: 'CenterOrgManage',
        component: CenterOrgManage,
        meta: {
          title: '分机构管理',
          icon: 'OfficeBuilding',
          role: 'center'
        }
      },
      // 膳食管理（用 meta.group 分组）
      {
        path: 'center/ingredient',
        name: 'CenterIngredient',
        component: () => import('@/views/center/IngredientManageView.vue'),
        meta: { title: '食材管理', icon: 'Food', role: 'center', group: '膳食管理', groupIcon: 'Food' }
      },
      {
        path: 'center/meal/price-analysis',
        name: 'PriceAnalysis',
        component: () => import('@/views/center/PriceAnalysisView.vue'),
        meta: { title: '价格分析', icon: 'TrendCharts', role: 'center', hidden: true, breadcrumb: ['食材管理', '价格分析'] }
      },
      {
        path: 'center/supplier',
        name: 'CenterSupplier',
        component: () => import('@/views/center/SupplierManageView.vue'),
        meta: { title: '供应商管理', icon: 'Van', role: 'center', group: '膳食管理', groupIcon: 'Food' }
      },
      {
        path: 'center/purchase',
        name: 'CenterPurchase',
        component: CenterProcurement,
        meta: { title: '采购申请', icon: 'ShoppingCart', role: 'center', group: '膳食管理', groupIcon: 'Food' }
      },
      // 账号设置（用 meta.group 分组，非嵌套路由）
      {
        path: 'center/account-manage',
        name: 'CenterAccountManage',
        component: () => import('@/views/operation/AccountManageView.vue'),
        meta: { title: '账号管理', icon: 'UserFilled', role: 'center', group: '账号设置', groupIcon: 'Setting' }
      },
      {
        path: 'center/role-manage',
        name: 'CenterRoleManage',
        component: () => import('@/views/operation/RoleManageView.vue'),
        meta: { title: '角色管理', icon: 'User', role: 'center', group: '账号设置', groupIcon: 'Setting' }
      },
      {
        path: 'center/account-setting-page',
        name: 'CenterAccountSettingPage',
        component: () => import('@/views/operation/AccountSettingView.vue'),
        meta: { title: '账号设置', icon: 'Tools', role: 'center', group: '账号设置', groupIcon: 'Setting' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (!to.meta.public && !userStore.isLoggedIn) {
    next('/login')
  } else {
    next()
  }
})

export default router
