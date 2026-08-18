import { get, post } from '../utils/request'

// 查房记录列表（nrs_ward_round_record 表）
export function getRoundsList(params) {
  return get('/web/institution/ward-round/record-list', params)
}

// 新增查房登记（批量提交老人查房结果）
export function submitRoundRecords(data) {
  return post('/web/institution/ward-round/submit', data)
}

// 获取单个老人的查房记录详情
export function getRoundDetail(id) {
  return get('/web/institution/ward-round/detail', { id })
}

// 更新单条查房记录
export function updateRoundRecord(data) {
  return post('/web/institution/ward-round/update', data)
}
