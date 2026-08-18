import { get } from '../utils/request'

// 家属端 - 服务提醒列表（复用日常记录接口）
export function getServiceReminders(params = {}) {
  return get('/web/institution/daily-record/list', {
    pageNum: 1,
    pageSize: 5,
    ...params
  })
}

// 家属端 - 服务日报列表（按日期分组）
export function getServiceDailyReports(params = {}) {
  return get('/web/institution/daily-record/list', {
    pageNum: 1,
    pageSize: 200,
    ...params
  })
}

// 家属端 - 服务日报详情（某日所有记录）
export function getDailyReportDetail(elderlyId, reportDate) {
  return get('/web/institution/daily-record/list', {
    elderlyId: elderlyId,
    pageNum: 1,
    pageSize: 100
  })
}

// 家属端 - 查房记录（含基本状况/生命体征/医生建议）
export function getWardRoundRecords(elderlyId) {
  return get('/web/institution/ward-round-record/list', {
    elderlyId: elderlyId,
    pageNum: 1,
    pageSize: 50
  })
}
