// 统一枚举字典映射
export const dictMap = {
  // 交易类型（运营端）
  transactionTypeOp: {
    INCOME: '收入',
    EXPENSE: '支出',
    DEPOSIT: '押金',
    REFUND: '退款'
  },
  // 交易类型（机构端）
  transactionTypeInst: {
    BED_FEE: '床位费',
    CARE_FEE: '护理费',
    MEAL_FEE: '餐费',
    MEDICAL_FEE: '医疗费',
    DEPOSIT: '押金',
    REFUND: '退款'
  },
  // 支付方式
  paymentMethod: {
    CASH: '现金',
    WECHAT: '微信',
    ALIPAY: '支付宝',
    BANK_CARD: '银行卡',
    BANK_TRANSFER: '银行转账',
    INSURANCE: '医保'
  },
  // 退住类型
  checkOutType: {
    NORMAL: '正常退住',
    DEATH: '身故退住',
    TRANSFER: '转院退住'
  },
  // 床位状态
  bedStatus: {
    AVAILABLE: '空闲',
    OCCUPIED: '占用',
    MAINTENANCE: '维修',
    RESERVED: '预留'
  },
  // 床位类型
  bedType: {
    STANDARD: '标准间',
    SINGLE: '单人间',
    DOUBLE: '双人间',
    SPECIAL: '特护房'
  },
  // 性别
  gender: {
    M: '男',
    F: '女',
    UNKNOWN: '未知'
  },
  // 用户角色
  userType: {
    ADMIN: '管理员',
    DOCTOR: '医生',
    NURSE: '护士',
    CAREGIVER: '护工',
    WORKER: '工作人员',
    FAMILY: '家属',
    TENANT: '租户'
  },
  // 入住类型
  checkInType: {
    NEW: '新入住',
    TRANSFER: '转入',
    RETURN: '返院'
  },
  // 护理任务类型
  careTaskType: {
    BATHING: '洗浴',
    FEEDING: '进食',
    MEDICATION: '用药',
    TURNING: '翻身',
    WALKING: '散步',
    EXERCISE: '康复训练'
  },
  // 护理任务/通用状态
  careTaskStatus: {
    PENDING: '待执行',
    DONE: '已完成',
    CANCELLED: '已取消',
    IN_PROGRESS: '进行中',
    COMPLETED: '已完成',
    PAUSED: '已暂停',
    OVERDUE: '已逾期',
    // 以下为全系统通用状态补全（保证页面不再出现英文枚举）
    SUBMITTED: '已提交',
    APPROVED: '已通过',
    REJECTED: '已驳回',
    CONFIRMED: '已确认',
    WAIVED: '已放弃',
    CHECKED_IN: '已入住',
    ACTIVE: '生效中',
    NORMAL: '正常',
    DISABLED: '禁用',
    COLLECTED: '已催收',
    SETTLED: '已核定',
    PAID: '已发'
  },
  // 健康记录类型
  vitalSignType: {
    BLOOD_PRESSURE: '血压',
    BLOOD_SUGAR: '血糖',
    HEART_RATE: '心率',
    TEMPERATURE: '体温',
    WEIGHT: '体重',
    OXYGEN: '血氧'
  },
  // 用药状态
  medicationStatus: {
    ACTIVE: '执行中',
    PAUSED: '暂停',
    COMPLETED: '已完成'
  },
  // 餐别
  mealType: {
    BREAKFAST: '早餐',
    LUNCH: '午餐',
    DINNER: '晚餐',
    SNACK: '加餐'
  },
  // 审批类型
  approvalType: {
    OUTING: '外出申请',
    BED_TRANSFER: '转床申请',
    REFUND: '退款申请',
    RECTIFICATION: '整改申请'
  },
  // 审批状态
  approvalStatus: {
    PENDING: '待审批',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  },
  // 外出审批状态
  outingStatus: {
    PENDING: '待审批',
    APPROVED: '审批通过',
    REJECTED: '审批拒绝'
  },
  // 启用/禁用状态（数字）
  enableStatus: {
    1: '启用',
    0: '禁用'
  },
  // 机构类型
  orgType: {
    HOSPITAL: '医院',
    NURSING_HOME: '养老院',
    DAY_CARE: '日间照料中心',
    COMMUNITY: '社区服务中心',
    REHAB: '康复中心'
  },
  // 采购状态
  procurementStatus: {
    PENDING: '待审批',
    APPROVED: '已审批',
    COMPLETED: '已完成'
  },
  // 公告类型
  noticeType: {
    NOTICE: '通知',
    ANNOUNCEMENT: '公告',
    ACTIVITY: '活动',
    HELP: '帮助',
    POLICY: '政策'
  },
  // 查房类型
  wardRoundType: {
    ROUTINE: '常规查房',
    FOLLOW_UP: '随访查房',
    NIGHT: '夜间查房',
    SPECIAL: '特殊查房'
  },
  // 字典类型
  dictType: {
    CARE_LEVEL: '护理等级',
    GENDER: '性别',
    MARITAL_STATUS: '婚姻状况',
    BED_STATUS: '床位状态',
    TASK_PRIORITY: '任务优先级',
    SOURCE_CHANNEL: '来源渠道'
  },
  // 字典编码
  dictCode: {
    // 护理等级
    SPECIAL: '特护',
    LEVEL1: '一级护理',
    LEVEL2: '二级护理',
    LEVEL3: '三级护理',
    // 性别
    M: '男',
    F: '女',
    // 婚姻状况
    MARRIED: '已婚',
    WIDOWED: '丧偶',
    SINGLE: '未婚',
    // 床位状态
    AVAILABLE: '空闲',
    OCCUPIED: '占用',
    RESERVED: '预留',
    REPAIR: '维修',
    // 任务优先级
    URGENT: '紧急',
    HIGH: '高',
    NORMAL: '普通',
    LOW: '低',
    // 来源渠道
    REFERRAL: '转介绍',
    ONLINE: '线上',
    WALK_IN: '自然到店'
  },
  // 任务优先级
  taskPriority: {
    URGENT: '紧急',
    HIGH: '高',
    NORMAL: '普通',
    LOW: '低'
  },
  // 婚姻状况
  maritalStatus: {
    MARRIED: '已婚',
    WIDOWED: '丧偶',
    SINGLE: '未婚',
    DIVORCED: '离异'
  },
  // 来源渠道
  sourceChannel: {
    REFERRAL: '转介绍',
    ONLINE: '线上',
    WALK_IN: '自然到店'
  },
  // 护理等级
  careLevel: {
    SPECIAL: '特护',
    LEVEL1: '一级护理',
    LEVEL2: '二级护理',
    LEVEL3: '三级护理'
  },
  // 家属关系
  relationship: {
    SON: '儿子',
    DAUGHTER: '女儿',
    SPOUSE: '配偶',
    FATHER: '父亲',
    MOTHER: '母亲',
    BROTHER: '兄弟',
    SISTER: '姐妹',
    GRANDSON: '孙子',
    GRANDDAUGHTER: '孙女',
    OTHER: '其他',
    GUARDIAN: '监护人',
    FRIEND: '朋友',
    NEIGHBOR: '邻居'
  }
}

/**
 * 获取枚举中文标签
 * @param {string} dictName - 字典名称
 * @param {string|number} value - 原始值
 * @param {string} defaultValue - 默认值
 */
export const getDictLabel = (dictName, value, defaultValue = value) => {
  const dict = dictMap[dictName]
  if (!dict) return defaultValue
  return dict[value] !== undefined ? dict[value] : defaultValue
}
