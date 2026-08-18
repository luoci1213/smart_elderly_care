import { get, post, request } from '../utils/request'

const BASE = '/web/institution'

// ==================== 投诉建议 ====================

/**
 * 获取投诉建议列表
 * @param {Object} params - { status, pageNum, pageSize, submitterName }
 */
export function getComplaintList(params) {
  return get(`${BASE}/complaint-suggestion/list`, params)
}

/**
 * 新增投诉建议
 * @param {Object} data - { title, content, type, phone, submitterName }
 */
export function createComplaint(data) {
  return request({
    url: `${BASE}/complaint-suggestion`,
    method: 'POST',
    data,
    header: { 'Content-Type': 'application/json' }
  })
}

/**
 * 更新投诉建议
 * @param {Number} id
 * @param {Object} data - { title, content }
 */
export function updateComplaint(id, data) {
  return request({
    url: `${BASE}/complaint-suggestion/${id}`,
    method: 'PUT',
    data,
    header: { 'Content-Type': 'application/json' }
  })
}

/**
 * 删除投诉建议
 */
export function deleteComplaint(id) {
  return request({
    url: `${BASE}/complaint-suggestion/${id}`,
    method: 'DELETE'
  })
}

// ==================== 家属信息 ====================

/**
 * 获取家属关联的老人信息（通过 family-elderly 接口）
 */
export function getMyElderly(userId) {
  return get(`${BASE}/family-elderly`, { userId })
}
