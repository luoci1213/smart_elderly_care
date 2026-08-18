import { get, post } from '../utils/request'

// ==================== 工作台 - 夜巡管理 ====================
export function getNightPatrolList(params = {}) {
  return get('/web/institution/workspace/night-patrol/list', params)
}
export function getNightPatrolDetail(id) {
  return get('/web/institution/workspace/night-patrol/detail', { id })
}
export function createNightPatrol(data) {
  return post('/web/institution/workspace/night-patrol/create', data)
}

// ==================== 工作台 - 错衣/缺衣登记 ====================
export function getLaundryRegList(params = {}) {
  return get('/web/institution/workspace/laundry-reg/list', params)
}
export function createLaundryReg(data) {
  return post('/web/institution/workspace/laundry-reg/create', data)
}

// ==================== 工作台 - 任务交接 ====================
export function getHandoverList(params = {}) {
  return get('/web/institution/workspace/handover/list', params)
}
export function getHandoverDetail(id) {
  return get('/web/institution/workspace/handover/detail', { id })
}
export function receiveHandover(data) {
  return post('/web/institution/workspace/handover/receive', data)
}
