import { get, post, request } from '../utils/request'
import { ORG_ID, APPROVAL_ORG_ID } from '../utils/config'

// 老人列表：不传 orgId 时返回全集团在住老人（演示库老人数据分布在多个分院）
export function getElderlyList(params = {}) {
  return get('/web/institution/elderly/list', params)
}

export function getElderlyDetail(elderlyId) {
  return get('/web/institution/elderly/' + elderlyId)
}

// 任务看板：orgId 必填，演示用集团机构 ORG_ID
export function getTaskBoard(params = {}) {
  return get('/web/institution/task/board', {
    orgId: ORG_ID,
    pageNum: 1,
    pageSize: 100,
    ...params
  })
}

// 审批列表：演示库审批数据在分院 APPROVAL_ORG_ID
export function getApprovalList(params = {}) {
  return get('/web/institution/approval/list', {
    orgId: APPROVAL_ORG_ID,
    pageNum: 1,
    pageSize: 100,
    ...params
  })
}

// ==================== 护工任务模块 ====================

// 护工任务 - 老人列表（含进度）
export function getCaregiverElderlyTasks(params = {}) {
  return get('/web/institution/caregiver-task/elderly-list', params)
}

// 某老人的任务明细
export function getCaregiverTaskList(elderlyId) {
  return get('/web/institution/caregiver-task/task-list', { elderlyId })
}

// 任务详情（含待办事项+日志）
export function getCaregiverTaskDetail(taskId) {
  return get('/web/institution/caregiver-task/detail', { taskId })
}

// 确认完成任务（后端用 @RequestParam，需 form 格式）
export function completeCaregiverTask(taskId) {
  return request({
    url: '/web/institution/caregiver-task/complete',
    method: 'POST',
    data: { taskId },
    header: { 'Content-Type': 'application/x-www-form-urlencoded' }
  })
}

// 交接确认检查（后端用 @RequestParam，需 form 格式）
export function checkHandover(elderlyId) {
  return request({
    url: '/web/institution/caregiver-task/handover-check',
    method: 'POST',
    data: { elderlyId },
    header: { 'Content-Type': 'application/x-www-form-urlencoded' }
  })
}

// ==================== 护工收入模块 ====================

// 收入统计（累计/可提现/本日）
export function getCaregiverIncomeSummary(userId, userName) {
  // 1. 工资表统计：累计收入 / 可提现收入（按月发放，与每日任务奖励无关）
  const salaryPromise = get('/web/institution/caregiver-salary/list', {
    pageNum: 1,
    pageSize: 1000,
    caregiverId: userId // 尝试后端过滤（如不支持则前端兜底过滤）
  }).then(res => {
    const list = (res && res.list) || []
    // 前端按护工名过滤，确保只算当前登录护工自己的工资
    const myList = userName
      ? list.filter(item => (item.caregiverName || '') === userName)
      : list
    let total = 0, withdrawable = 0
    myList.forEach(item => {
      const amount = parseFloat(item.actualAmount) || 0
      total += amount
      const status = (item.status || '').toUpperCase()
      if (status !== 'PAID' && status !== 'COMPLETED' && status !== 'DISABLED') {
        withdrawable += amount
      }
    })
    return {
      totalIncome: total.toFixed(2),
      withdrawable: withdrawable.toFixed(2)
    }
  })

  // 2. 本日收入：统计今天该护工完成任务获得的奖励积分折算金额
  const todayPromise = get('/web/institution/caregiver-task/today-reward', {
    caregiverName: userName
  }).then(res => {
    const data = (res && res.data) || res || {}
    return (data.amount != null && data.amount !== '') ? String(data.amount) : '0.00'
  }).catch(() => '0.00')

  return Promise.all([salaryPromise, todayPromise]).then(([salary, todayIncome]) => {
    return {
      ...salary,
      todayIncome: todayIncome
    }
  })
}

// 收入明细记录（按护工+月份筛选，来自已完成任务）
export function getCaregiverIncomeRecords(userName, month) {
  return get('/web/institution/caregiver-task/completed-list', {
    caregiverName: userName || '',
    month: month || ''
  }).then(res => {
    const list = (res && res.data) || res || []
    return Array.isArray(list) ? list.map(item => ({
      time: item.time || item.completed_at || '',
      taskName: item.taskName || item.task_name || '完成任务',
      points: item.points || 0,
      amount: item.amount || '0.00',
      elderlyName: item.elderlyName || ''
    })) : []
  })
}

// ==================== 我的任务模块 ====================

// 护工个人任务列表（按状态筛选）
export function getCaregiverMyTasks(status) {
  // 复用老人任务列表接口，获取当前护工的所有任务
  return get('/web/institution/caregiver-task/elderly-list').then(res => {
    const elderlyList = (res && res.data) || res || []
    const allTasks = []
    elderlyList.forEach(e => {
      if (e.taskNames) {
        e.taskNames.split(',').forEach(name => {
          allTasks.push({
            taskName: name.trim(),
            status: e.completedCount >= e.totalCount ? 'COMPLETED' : 'IN_PROGRESS',
            elderlyName: e.elderlyName,
            bedNo: e.bedNo,
            caregiverName: e.caregiverName || '',
            scheduledTime: e.latestTaskTime || ''
          })
        })
      }
    })
    // 按状态过滤
    if (status && status !== 'ALL') {
      return allTasks.filter(t => t.status === status)
    }
    return allTasks
  })
}
