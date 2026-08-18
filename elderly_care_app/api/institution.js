import { get, post } from '../utils/request'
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

// 确认完成任务
export function completeCaregiverTask(taskId) {
  return post('/web/institution/caregiver-task/complete', { taskId })
}

// 交接确认检查
export function checkHandover(elderlyId) {
  return post('/web/institution/caregiver-task/handover-check', { elderlyId })
}
